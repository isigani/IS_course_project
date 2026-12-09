package ru.itmo.sharely.core.service.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.dto.user.PassportDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.entity.user.PassportAccess;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.repository.user.ClientProfileRepository;
import ru.itmo.sharely.core.repository.user.PassportAccessRepository;
import ru.itmo.sharely.core.repository.rental.RentalRepository;
import ru.itmo.sharely.core.security.passport.PassportCipher;
import ru.itmo.sharely.core.security.passport.PassportData;
import ru.itmo.sharely.core.service.booking.ClientRentals;
import ru.itmo.sharely.core.service.operations.HandoverService;
import ru.itmo.sharely.core.service.operations.PointStaff;

import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class PassportService {

    private static final int ADULT_AGE = 18;
    private static final int PASSPORT_AGE = 14;
    private static final String NOT_SET = "Паспорт не указан";
    private static final String UNREADABLE = "Паспорт нужно указать заново";

    private final ClientRentals clientRentals;
    private final ClientProfileRepository clients;
    private final RentalRepository rentals;
    private final PassportCipher cipher;
    private final PointStaff pointStaff;
    private final PassportAccessRepository accessLog;

    @Transactional(readOnly = true)
    public PassportDto.Mine mine() {
        ClientProfile client = clientRentals.currentClient();
        Optional<PassportData> passport = cipher.decrypt(client.getPassportEncrypted());
        return new PassportDto.Mine(client.getVerification(), passport.map(PassportData::masked).orElse(null),
                client.getBirthDate(), note(client, passport));
    }

    public PassportDto.Mine submit(PassportDto.Request request) {
        ClientProfile client = clientRentals.lockCurrentClient();
        if (client.getVerification() == ClientProfile.Verification.VERIFIED) {
            throw ApiException.conflict("Паспорт уже проверен сотрудником, изменить его можно только в пункте выдачи");
        }
        LocalDate today = LocalDate.now();
        if (request.birthDate().plusYears(ADULT_AGE).isAfter(today)) {
            throw ApiException.conflict("Арендовать оборудование могут только лица старше " + ADULT_AGE + " лет");
        }
        if (request.issueDate().isBefore(request.birthDate().plusYears(PASSPORT_AGE))) {
            throw ApiException.badRequest("Дата выдачи паспорта не согласуется с датой рождения");
        }
        PassportData passport = new PassportData(request.series(), request.number(), request.issueDate());
        String hash = cipher.hash(passport);
        if (clients.existsByPassportHashAndIdNot(hash, client.getId())) {
            throw ApiException.conflict("Этот паспорт уже привязан к другой учетной записи");
        }
        client.setPassportEncrypted(cipher.encrypt(passport));
        client.setPassportHash(hash);
        client.setBirthDate(request.birthDate());
        client.setVerification(ClientProfile.Verification.PENDING);
        clients.flush();
        log.atInfo()
                .addKeyValue("clientId", client.getId())
                .addKeyValue("verification", client.getVerification())
                .log("Клиент указал паспортные данные");
        return new PassportDto.Mine(client.getVerification(), passport.masked(), client.getBirthDate(),
                note(client, Optional.of(passport)));
    }

    @Transactional(readOnly = true)
    public PassportDto.ForStaff masked(long rentalId) {
        Rental rental = atPoint(rentalId);
        PassportData passport = readable(rental.getClient());
        return view(rental, passport.masked(), null, false);
    }

    public PassportDto.ForStaff reveal(long rentalId) {
        Rental rental = atPoint(rentalId);
        AppUser viewer = pointStaff.currentAt(rental.getPoint(), "просмотр паспорта по аренде №" + rentalId);
        PassportData passport = readable(rental.getClient());
        PassportAccess access = new PassportAccess();
        access.setClient(rental.getClient());
        access.setViewer(viewer);
        access.setRental(rental);
        accessLog.save(access);
        log.atInfo()
                .addKeyValue("clientId", rental.getClient().getId())
                .addKeyValue("rentalId", rentalId)
                .addKeyValue("viewerId", viewer.getId())
                .addKeyValue("accessId", access.getId())
                .log("Полный просмотр паспорта клиента");
        return view(rental, passport.full(), passport.issueDate(), true);
    }

    @Transactional(readOnly = true)
    public Page<PassportDto.Access> accessLog(Long clientId, Pageable pageable) {
        return (clientId == null ? accessLog.findAllByOrderByIdDesc(pageable)
                : accessLog.findByClient_IdOrderByIdDesc(clientId, pageable)).map(PassportDto.Access::from);
    }

    private Rental atPoint(long rentalId) {
        Rental rental = rentals.findById(rentalId).orElseThrow(() -> ApiException.notFound("Rental", rentalId));
        pointStaff.currentAt(rental.getPoint(), "паспорт по аренде №" + rentalId);
        if (!HandoverService.AT_POINT.contains(rental.getStatus())) {
            throw ApiException.conflict("Паспорт доступен только при выдаче и приеме, статус аренды " + rental.getStatus());
        }
        return rental;
    }

    private PassportData readable(ClientProfile client) {
        if (client.getPassportEncrypted() == null) {
            throw ApiException.conflict("Клиент не указал паспортные данные в профиле");
        }
        return cipher.decrypt(client.getPassportEncrypted())
                .orElseThrow(() -> ApiException.conflict("Паспорт клиента не расшифровывается: попросите указать его заново"));
    }

    private static PassportDto.ForStaff view(Rental rental, String passport, LocalDate issueDate, boolean full) {
        ClientProfile client = rental.getClient();
        return new PassportDto.ForStaff(rental.getId(), client.getId(), client.getUser().getFullName(),
                client.getBirthDate(), client.getVerification(), passport, issueDate, full);
    }

    private static String note(ClientProfile client, Optional<PassportData> passport) {
        if (client.getPassportEncrypted() == null) {
            return NOT_SET + ": до проверки доступны только модели класса A с самовывозом";
        }
        if (passport.isEmpty()) {
            return UNREADABLE;
        }
        return switch (client.getVerification()) {
            case VERIFIED -> "Паспорт проверен сотрудником";
            default -> "До проверки доступны только модели класса A с самовывозом. Возьмите паспорт на первую выдачу";
        };
    }
}

package ru.itmo.sharely.core.service.inspection;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.inspection.InspectionDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.inspection.Inspection;
import ru.itmo.sharely.core.entity.rental.Rental;

@Service
public class InspectionService extends CrudService<Inspection, Long, InspectionDto.Request, InspectionDto.Response> {

    public InspectionService(EntityRepository repository) {
        super(repository, Inspection.class, Inspection::new, InspectionDto.Response::from);
    }

    @Override
    protected void apply(Inspection inspection, InspectionDto.Request request) {
        inspection.setRental(find(Rental.class, request.rentalId()));
        inspection.setTechnician(find(AppUser.class, request.technicianId()));
        inspection.setResult(request.result());
        setIfPresent(request.sanitized(), inspection::setSanitized);
        inspection.setComment(request.comment());
        inspection.setFinishedAt(request.finishedAt());
    }
}

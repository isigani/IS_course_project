package ru.itmo.sharely.core.service;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.InspectionDto;
import ru.itmo.sharely.core.entity.AppUser;
import ru.itmo.sharely.core.entity.Inspection;
import ru.itmo.sharely.core.entity.Rental;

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
        if (request.sanitized() != null) {
            inspection.setSanitized(request.sanitized());
        }
        inspection.setComment(request.comment());
        inspection.setFinishedAt(request.finishedAt());
    }
}

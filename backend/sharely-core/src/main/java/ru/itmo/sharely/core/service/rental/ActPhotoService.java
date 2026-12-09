package ru.itmo.sharely.core.service.rental;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.rental.ActPhotoDto;
import ru.itmo.sharely.core.entity.rental.ActPhoto;
import ru.itmo.sharely.core.entity.rental.HandoverAct;

@Service
public class ActPhotoService extends CrudService<ActPhoto, Long, ActPhotoDto.Request, ActPhotoDto.Response> {

    public ActPhotoService(EntityRepository repository) {
        super(repository, ActPhoto.class, ActPhoto::new, ActPhotoDto.Response::from);
    }

    @Override
    protected void apply(ActPhoto actPhoto, ActPhotoDto.Request request) {
        actPhoto.setAct(find(HandoverAct.class, request.actId()));
        actPhoto.setUrl(request.url());
    }
}

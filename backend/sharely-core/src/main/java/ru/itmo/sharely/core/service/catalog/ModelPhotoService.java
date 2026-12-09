package ru.itmo.sharely.core.service.catalog;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.catalog.ModelPhotoDto;
import ru.itmo.sharely.core.entity.catalog.EquipmentModel;
import ru.itmo.sharely.core.entity.catalog.ModelPhoto;

@Service
public class ModelPhotoService extends CrudService<ModelPhoto, Long, ModelPhotoDto.Request, ModelPhotoDto.Response> {

    public ModelPhotoService(EntityRepository repository) {
        super(repository, ModelPhoto.class, ModelPhoto::new, ModelPhotoDto.Response::from);
    }

    @Override
    protected void apply(ModelPhoto modelPhoto, ModelPhotoDto.Request request) {
        modelPhoto.setModel(find(EquipmentModel.class, request.modelId()));
        modelPhoto.setUrl(request.url());
        modelPhoto.setSortOrder(request.sortOrder());
    }
}

package ru.itmo.sharely.core.service.system;

import org.springframework.stereotype.Service;
import ru.itmo.sharely.common.CrudService;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.core.dto.system.SettingDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.system.Setting;

@Service
public class SettingService extends CrudService<Setting, Long, SettingDto.Request, SettingDto.Response> {

    public SettingService(EntityRepository repository) {
        super(repository, Setting.class, Setting::new, SettingDto.Response::from);
    }

    @Override
    protected void apply(Setting setting, SettingDto.Request request) {
        setting.setKey(request.key());
        setting.setValue(request.value());
        setting.setValueType(request.valueType());
        setting.setDescription(request.description());
        setting.setUpdatedBy(findOrNull(AppUser.class, request.updatedById()));
    }
}

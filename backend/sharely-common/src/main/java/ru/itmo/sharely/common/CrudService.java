package ru.itmo.sharely.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@Slf4j
@Transactional
public abstract class CrudService<E, ID, REQ, RES> {

    protected final EntityRepository repository;
    private final Class<E> type;
    private final Supplier<E> factory;
    private final Function<E, RES> mapper;

    protected CrudService(EntityRepository repository, Class<E> type, Supplier<E> factory, Function<E, RES> mapper) {
        this.repository = repository;
        this.type = type;
        this.factory = factory;
        this.mapper = mapper;
    }

    protected abstract void apply(E entity, REQ request);

    @Transactional(readOnly = true)
    public Page<RES> findAll(Pageable pageable) {
        return repository.findAll(type, pageable).map(mapper);
    }

    @Transactional(readOnly = true)
    public RES findById(ID id) {
        return mapper.apply(find(type, id));
    }

    public RES create(REQ request) {
        E entity = factory.get();
        apply(entity, request);
        Object id = repository.getId(entity);
        if (id != null && repository.findById(type, id).isPresent()) {
            throw ApiException.conflict("Запись уже есть: " + type.getSimpleName() + ", id = " + id);
        }
        E saved = repository.save(entity);
        logChange("Запись создана", saved);
        return mapper.apply(saved);
    }

    public RES update(ID id, REQ request) {
        E entity = find(type, id);
        apply(entity, request);
        E saved = repository.save(entity);
        logChange("Запись изменена", saved);
        return mapper.apply(saved);
    }

    public void delete(ID id) {
        E entity = find(type, id);
        repository.delete(entity);
        logChange("Запись удалена", entity);
    }

    protected <T> T find(Class<T> entityType, Object id) {
        return repository.findById(entityType, id)
                .orElseThrow(() -> ApiException.notFound(entityType.getSimpleName(), id));
    }

    protected <T> T findOrNull(Class<T> entityType, Object id) {
        return id == null ? null : find(entityType, id);
    }

    protected static <V> void setIfPresent(V value, Consumer<V> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }

    private void logChange(String message, E entity) {
        log.atInfo()
                .addKeyValue("entity", type.getSimpleName())
                .addKeyValue("id", repository.getId(entity))
                .log(message);
    }
}

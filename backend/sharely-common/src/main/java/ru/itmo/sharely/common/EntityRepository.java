package ru.itmo.sharely.common;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class EntityRepository {

    private final EntityManager entityManager;

    public <E> Page<E> findAll(Class<E> type, Pageable pageable) {
        return new SimpleJpaRepository<E, Object>(type, entityManager).findAll(pageable);
    }

    public <E> Optional<E> findById(Class<E> type, Object id) {
        return Optional.ofNullable(entityManager.find(type, id));
    }

    public Object getId(Object entity) {
        return entityManager.getEntityManagerFactory().getPersistenceUnitUtil().getIdentifier(entity);
    }

    public <E> E save(E entity) {
        E saved = entity;
        if (!entityManager.contains(entity)) {
            if (getId(entity) == null) {
                entityManager.persist(entity);
            } else {
                saved = entityManager.merge(entity);
            }
        }
        entityManager.flush();
        entityManager.refresh(saved);
        return saved;
    }

    public void delete(Object entity) {
        entityManager.remove(entity);
        entityManager.flush();
    }
}

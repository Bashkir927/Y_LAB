package com.y_lab.market.repository;

import com.y_lab.market.exception.EntityNotFoundException;
import com.y_lab.market.model.Identifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Универсальный in-memory репозиторий с автоинкрементом ID.
 */
public class InMemoryRepository<T extends Identifiable<Long>> implements Repository<T, Long> {

    private final Map<Long, T> storage = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0L);

    @Override
    public synchronized T save(T entity) {
        if (entity.getId() == null) {
            long id = idSequence.incrementAndGet();
            entity.setId(id);
        } else {
            long currentId = entity.getId();
            long sequenceValue = idSequence.get();
            if (currentId > sequenceValue) {
                idSequence.set(currentId);
            }
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public synchronized T findById(Long id) {
        T found = storage.get(id);
        if (found == null) {
            //System.out.println("Товара с таким ID не существует");
            throw new EntityNotFoundException("Entity not found by id=" + id);
        }
        return found;
    }

    @Override
    public synchronized List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storage.values()));
    }

    @Override
    public synchronized void deleteById(Long id) {
        T removed = storage.remove(id);
        if (removed == null) {
            //System.out.println("Товара с таким ID не существует");
            throw new EntityNotFoundException("Entity not found by id=" + id);
        }
    }

    @Override
    public synchronized void deleteAll() {
        storage.clear();
    }
}



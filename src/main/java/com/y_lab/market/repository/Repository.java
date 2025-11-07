package com.y_lab.market.repository;

import java.util.List;

/**
 * Базовый CRUD-контракт репозитория.
 */
public interface Repository<T, ID> {

    /**
     * Сохраняет сущность.
     */
    T save(T entity);

    /**
     * Возвращает сущность по идентификатору или кидает исключение, если не найдена.
     */
    T findById(ID id);

    /**
     * Возвращает все сущности.
     */
    List<T> findAll();

    /**
     * Удаляет сущность по идентификатору или кидает исключение, если не найдена.
     */
    void deleteById(ID id);

    /**
     * Удаляет все сущности.
     */
    void deleteAll();
}



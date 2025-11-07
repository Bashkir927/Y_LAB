package com.y_lab.market.service;

/**
 * Сервис записи событий в аудит.
 */
public interface AuditService {

    /**
     * Записывает событие аудита.
     *
     * @param userId идентификатор пользователя
     * @param action действие
     */
    void log(Long userId, String action);
}




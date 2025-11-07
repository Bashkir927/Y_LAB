package com.y_lab.market.service.impl;

import com.y_lab.market.model.AuditLog;
import com.y_lab.market.repository.AuditLogRepository;
import com.y_lab.market.service.AuditService;

import java.time.Instant;
import java.util.Objects;

/**
 * Реализация {@link AuditService} на базе репозитория аудита.
 */
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = Objects.requireNonNull(auditLogRepository);
    }

    @Override
    public void log(Long userId, String action) {
        AuditLog log = new AuditLog(null, userId, action, Instant.now());
        auditLogRepository.save(log);
    }
}




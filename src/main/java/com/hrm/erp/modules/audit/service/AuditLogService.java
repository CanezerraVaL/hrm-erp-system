package com.hrm.erp.modules.audit.service;

import com.hrm.erp.modules.audit.entity.AuditLog;
import com.hrm.erp.modules.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository repository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(AuditLog auditLog) {
        Objects.requireNonNull(auditLog, "AuditLog entity cannot be null");
        repository.save(auditLog);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getTrailByUserId(UUID userId, LocalDateTime start, LocalDateTime end) {
        return repository.findByUserIdAndTimestampBetween(userId, start, end);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getTrailByEntity(String entityType, UUID entityId) {
        return repository.findByEntityTypeAndEntityId(entityType, entityId);
    }
}
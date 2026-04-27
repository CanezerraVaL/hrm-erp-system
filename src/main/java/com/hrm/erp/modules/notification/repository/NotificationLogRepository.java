package com.hrm.erp.modules.notification.repository;

import com.hrm.erp.modules.notification.domain.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, UUID> {
    List<NotificationLog> findByStatus(String status);
    List<NotificationLog> findByRecipientEmail(String email);
    List<NotificationLog> findByNotificationType(String type);
}
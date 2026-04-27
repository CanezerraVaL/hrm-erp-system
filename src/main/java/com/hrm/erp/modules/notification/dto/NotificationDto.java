package com.hrm.erp.modules.notification.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDto {
    private String recipientEmail;
    private String subject;
    private String templateName;
    private String notificationType;
}
package com.hrm.erp.modules.notification.service;

import com.hrm.erp.modules.workflow.domain.WorkflowInstance;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final EmailService emailService;

    public void sendWorkflowNotification(WorkflowInstance instance, String template, String subject, int stepNumber) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("workflowId", instance.getId().toString());
        variables.put("entityType", instance.getEntityType());
        variables.put("entityId", instance.getEntityId().toString());
        variables.put("stepNumber", stepNumber);
        variables.put("status", instance.getStatus().name());
        variables.put("createdAt", instance.getCreatedAt());

        // In production, lookup actual email by user ID
        String recipientEmail = "manager@hrm-erp.com"; // Placeholder

        emailService.sendEmail(recipientEmail, subject, template, variables);
    }

    public void sendTestEmail(String to) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("message", "This is a test email from HRM ERP System");
        variables.put("timestamp", java.time.ZonedDateTime.now());

        emailService.sendEmail(to, "Test Email - HRM ERP", "email-template", variables);
    }

    public void sendPayslipNotification(String to, String employeeName, String month, String year) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("employeeName", employeeName);
        variables.put("month", month);
        variables.put("year", year);

        emailService.sendEmail(to, "Payslip Available - " + month + " " + year, "payslip-ready", variables);
    }
}
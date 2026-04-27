package com.hrm.erp.modules.notification.service;

import com.hrm.erp.modules.notification.domain.NotificationLog;
import com.hrm.erp.modules.notification.repository.NotificationLogRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.ZonedDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final NotificationLogRepository notificationLogRepository;

    public void sendEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        try {
            Context context = new Context();
            variables.forEach(context::setVariable);

            String body = templateEngine.process("email/" + templateName, context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("noreply@hrm-erp.com");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);

            mailSender.send(message);

            logNotification(to, subject, body, "SENT", null);
            log.info("Email sent successfully to: {}", to);

        } catch (MessagingException e) {
            log.error("Failed to send email to: {}", to, e);
            logNotification(to, subject, "", "FAILED", e.getMessage());
        }
    }

    private void logNotification(String to, String subject, String body, String status, String error) {
        NotificationLog log = NotificationLog.builder()
            .recipientEmail(to)
            .subject(subject)
            .messageBody(body)
            .status(status)
            .errorMessage(error)
            .sentAt("SENT".equals(status) ? ZonedDateTime.now() : null)
            .build();
        notificationLogRepository.save(log);
    }
}
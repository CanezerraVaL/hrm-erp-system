package com.hrm.erp.modules.notification.controller;

import com.hrm.erp.modules.notification.domain.NotificationLog;
import com.hrm.erp.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/test")
    public ResponseEntity<String> sendTestEmail(@RequestParam String to) {
        notificationService.sendTestEmail(to);
        return ResponseEntity.ok("Test email sent to: " + to);
    }

    @GetMapping("/logs")
    public ResponseEntity<List<NotificationLog>> getNotificationLogs(
            @RequestParam(required = false) String status) {
        // Would need repository method - simplified for now
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/logs/{id}")
    public ResponseEntity<NotificationLog> getNotificationLog(@PathVariable UUID id) {
        // Would need repository method - simplified for now
        return ResponseEntity.notFound().build();
    }
}
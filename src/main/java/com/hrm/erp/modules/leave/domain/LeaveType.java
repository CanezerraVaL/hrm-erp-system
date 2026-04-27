package com.hrm.erp.modules.leave.domain;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "leave_types")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveType {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(unique = true, nullable = false, length = 20)
    private String code;

    @Column(name = "default_days")
    private Integer defaultDays;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_at")
    private java.time.ZonedDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = java.time.ZonedDateTime.now();
        if (this.isActive == null) this.isActive = true;
    }
}
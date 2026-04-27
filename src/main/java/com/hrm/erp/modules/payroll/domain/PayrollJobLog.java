package com.hrm.erp.modules.payroll.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "payroll_job_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollJobLog {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String jobName;

    @Column(nullable = false)
    private ZonedDateTime executionDate;

    @Builder.Default
    @Column(length = 20)
    private String status = "PENDING"; // PENDING, SUCCESS, FAILED

    @Builder.Default
    private Integer recordsProcessed = 0;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @CreationTimestamp
    @Column(updatable = false)
    private ZonedDateTime createdAt;
}

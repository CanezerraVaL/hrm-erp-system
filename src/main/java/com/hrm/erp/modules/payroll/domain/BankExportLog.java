package com.hrm.erp.modules.payroll.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "bank_export_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankExportLog {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Builder.Default
    @Column(length = 10)
    private String exportFormat = "CSV";

    @Column(length = 255)
    private String filePath;

    private UUID exportedBy;

    @CreationTimestamp
    @Column(updatable = false)
    private ZonedDateTime createdAt;
}

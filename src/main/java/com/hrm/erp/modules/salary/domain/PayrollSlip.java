package com.hrm.erp.modules.salary.domain;

import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "payroll_slips")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PayrollSlip {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "month", nullable = false)
    private Integer month;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "gross_salary", precision = 10, scale = 2)
    private BigDecimal grossSalary;

    @Column(name = "total_deductions", precision = 10, scale = 2)
    private BigDecimal totalDeductions;

    @Column(name = "net_salary", precision = 10, scale = 2)
    private BigDecimal netSalary;

    @Column(name = "status", length = 20)
    private String status; // DRAFT, GENERATED, PAID

    @Column(name = "generated_at")
    private ZonedDateTime generatedAt;

    @PrePersist
    public void prePersist() {
        this.generatedAt = ZonedDateTime.now();
        if (this.status == null) this.status = "DRAFT";
    }
}
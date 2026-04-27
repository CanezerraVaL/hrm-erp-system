package com.hrm.erp.modules.salary.domain;

import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "salary_structures")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SalaryStructure {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "basic_pay", precision = 10, scale = 2)
    private BigDecimal basicPay;

    @Column(name = "hra", precision = 10, scale = 2)
    private BigDecimal hra;

    @Column(name = "special_allowance", precision = 10, scale = 2)
    private BigDecimal specialAllowance;

    @Column(name = "total_gross", precision = 10, scale = 2)
    private BigDecimal totalGross;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "created_at")
    private ZonedDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = ZonedDateTime.now();
        if (this.isActive == null) this.isActive = true;
        // Auto-calculate Gross if not set
        if (this.totalGross == null && this.basicPay != null) {
            this.totalGross = this.basicPay
                    .add(this.hra != null ? this.hra : BigDecimal.ZERO)
                    .add(this.specialAllowance != null ? this.specialAllowance : BigDecimal.ZERO);
        }
    }
}
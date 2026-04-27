package com.hrm.erp.modules.salary.domain;

import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "tax_settings")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TaxSetting {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "min_gross", precision = 10, scale = 2, nullable = false)
    private BigDecimal minGross;

    @Column(name = "max_gross", precision = 10, scale = 2)
    private BigDecimal maxGross;

    @Column(name = "tax_percentage", precision = 5, scale = 2, nullable = false)
    private BigDecimal taxPercentage;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_at")
    private ZonedDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = ZonedDateTime.now();
        if (this.isActive == null) this.isActive = true;
    }
}
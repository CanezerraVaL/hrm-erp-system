package com.hrm.erp.modules.employee.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.Instant;

@Entity
@Table(name = "db_sequences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DbSequence {

    @Id
    @Column(name = "seq_name", length = 50)
    private String seqName;

    @Column(name = "current_value", nullable = false)
    private Long currentValue;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
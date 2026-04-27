package com.hrm.erp.modules.workflow.domain;

import com.hrm.erp.modules.workflow.enums.WorkflowStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "workflow_instances")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowInstance {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_definition_id", nullable = false)
    private WorkflowDefinition workflowDefinition;

    @Column(nullable = false, length = 50)
    private String entityType; // LEAVE_REQUEST, PAYROLL_SLIP

    @Column(nullable = false)
    private UUID entityId;

    @Column(nullable = false)
    private UUID initiatedBy;

    @Builder.Default
    @Column(nullable = false)
    private Integer currentStep = 1;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WorkflowStatus status = WorkflowStatus.PENDING;

    @CreationTimestamp
    @Column(updatable = false)
    private ZonedDateTime createdAt;

    private ZonedDateTime completedAt;
}
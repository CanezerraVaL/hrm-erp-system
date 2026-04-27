package com.hrm.erp.modules.workflow.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "workflow_steps")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowStep {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_definition_id", nullable = false)
    private WorkflowDefinition workflowDefinition;

    @Column(nullable = false)
    private Integer stepOrder;

    @Column(nullable = false, length = 50)
    private String approverRole; // MANAGER, HR, ADMIN

    private UUID approverId; // Specific user if assigned

    @Builder.Default
    @Column(nullable = false)
    private Boolean isRequired = true;

    @CreationTimestamp
    @Column(updatable = false)
    private ZonedDateTime createdAt;
}
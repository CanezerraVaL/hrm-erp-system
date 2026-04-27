package com.hrm.erp.modules.workflow.dto;

import com.hrm.erp.modules.workflow.enums.WorkflowStatus;
import lombok.*;

import java.time.ZonedDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalResponseDto {
    private UUID workflowInstanceId;
    private String entityType;
    private UUID entityId;
    private WorkflowStatus status;
    private Integer currentStep;
    private Integer totalSteps;
    private String message;
    private ZonedDateTime completedAt;
}
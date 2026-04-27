package com.hrm.erp.modules.workflow.dto;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalRequestDto {
    private UUID workflowInstanceId;
    private UUID approverId;
    private String action; // APPROVED, REJECTED
    private String comments;
}
package com.hrm.erp.modules.workflow.service;

import com.hrm.erp.modules.workflow.domain.ApprovalHistory;
import com.hrm.erp.modules.workflow.domain.WorkflowInstance;
import com.hrm.erp.modules.workflow.dto.ApprovalRequestDto;
import com.hrm.erp.modules.workflow.dto.ApprovalResponseDto;
import com.hrm.erp.modules.workflow.repository.ApprovalHistoryRepository;
import com.hrm.erp.modules.workflow.repository.WorkflowInstanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final WorkflowService workflowService;
    private final WorkflowInstanceRepository instanceRepository;
    private final ApprovalHistoryRepository historyRepository;

    public ApprovalResponseDto approve(ApprovalRequestDto request, UUID approverId) {
        return workflowService.processApproval(
            request.getWorkflowInstanceId(),
            approverId,
            "APPROVED",
            request.getComments()
        );
    }

    public ApprovalResponseDto reject(ApprovalRequestDto request, UUID approverId) {
        return workflowService.processApproval(
            request.getWorkflowInstanceId(),
            approverId,
            "REJECTED",
            request.getComments()
        );
    }

    public List<WorkflowInstance> getPendingApprovalsForUser(UUID userId) {
        return workflowService.getPendingApprovals(userId);
    }

    public List<ApprovalHistory> getHistoryForEntity(String entityType, UUID entityId) {
        WorkflowInstance instance = instanceRepository
            .findByEntityTypeAndEntityIdAndStatus(entityType, entityId, null)
            .orElse(null);
        
        if (instance == null) {
            return List.of();
        }
        
        return historyRepository.findByWorkflowInstanceId(instance.getId());
    }
}
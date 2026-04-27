package com.hrm.erp.modules.workflow.service;

import com.hrm.erp.modules.workflow.domain.*;
import com.hrm.erp.modules.workflow.dto.ApprovalResponseDto;
import com.hrm.erp.modules.workflow.enums.WorkflowStatus;
import com.hrm.erp.modules.workflow.enums.WorkflowType;
import com.hrm.erp.modules.workflow.repository.*;
import com.hrm.erp.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final WorkflowInstanceRepository instanceRepository;
    private final WorkflowDefinitionRepository definitionRepository;
    private final WorkflowStepRepository stepRepository;
    private final ApprovalHistoryRepository historyRepository;
    private final NotificationService notificationService;

    @Transactional
    public WorkflowInstance startWorkflow(String entityType, UUID entityId, UUID initiatedBy, WorkflowType workflowType) {
        // Find active workflow definition for this type
        WorkflowDefinition definition = definitionRepository
            .findByWorkflowTypeAndIsActiveTrue(workflowType)
            .orElseThrow(() -> new RuntimeException("No active workflow defined for type: " + workflowType));

        // Create workflow instance
        WorkflowInstance instance = WorkflowInstance.builder()
            .workflowDefinition(definition)
            .entityType(entityType)
            .entityId(entityId)
            .initiatedBy(initiatedBy)
            .currentStep(1)
            .status(WorkflowStatus.PENDING)
            .build();

        WorkflowInstance savedInstance = instanceRepository.save(instance);

        // Log initial pending action
        ApprovalHistory history = ApprovalHistory.builder()
            .workflowInstance(savedInstance)
            .action("PENDING")
            .build();
        historyRepository.save(history);

        // Notify first approver
        notifyApprover(savedInstance, 1);

        return savedInstance;
    }

    @Transactional
    public ApprovalResponseDto processApproval(UUID workflowInstanceId, UUID approverId, String action, String comments) {
        WorkflowInstance instance = instanceRepository.findById(workflowInstanceId)
            .orElseThrow(() -> new RuntimeException("Workflow instance not found"));

        if (instance.getStatus() != WorkflowStatus.PENDING && instance.getStatus() != WorkflowStatus.IN_PROGRESS) {
            throw new RuntimeException("Workflow is not in pending state");
        }

        // Get current step
        List<WorkflowStep> steps = stepRepository.findByWorkflowDefinitionIdOrderByStepOrderAsc(
            instance.getWorkflowDefinition().getId());
        
        WorkflowStep currentStep = steps.stream()
            .filter(s -> s.getStepOrder() == instance.getCurrentStep())
            .findFirst()
            .orElseThrow(() -> new RuntimeException("No step found for current level"));

        // Record approval history
        ApprovalHistory history = ApprovalHistory.builder()
            .workflowInstance(instance)
            .step(currentStep)
            .approverId(approverId)
            .action(action)
            .comments(comments)
            .build();
        historyRepository.save(history);

        ApprovalResponseDto response;

        if ("REJECTED".equalsIgnoreCase(action)) {
            instance.setStatus(WorkflowStatus.REJECTED);
            instance.setCompletedAt(ZonedDateTime.now());
            response = buildResponse(instance, steps.size(), "Request rejected");
            notifyRejection(instance, approverId, comments);
        } else if ("APPROVED".equalsIgnoreCase(action)) {
            if (instance.getCurrentStep() >= steps.size()) {
                // Final approval
                instance.setStatus(WorkflowStatus.APPROVED);
                instance.setCompletedAt(ZonedDateTime.now());
                response = buildResponse(instance, steps.size(), "Request fully approved");
                notifyFinalApproval(instance);
            } else {
                // Move to next step
                instance.setCurrentStep(instance.getCurrentStep() + 1);
                instance.setStatus(WorkflowStatus.IN_PROGRESS);
                response = buildResponse(instance, steps.size(), "Approved, moved to next level");
                notifyApprover(instance, instance.getCurrentStep());
            }
        } else {
            throw new RuntimeException("Invalid action: " + action);
        }

        instanceRepository.save(instance);
        return response;
    }

    public List<WorkflowInstance> getPendingApprovals(UUID userId) {
        // This would need user role lookup - simplified for MVP
        return instanceRepository.findByStatus(WorkflowStatus.PENDING);
    }

    public List<ApprovalHistory> getApprovalHistory(UUID workflowInstanceId) {
        return historyRepository.findByWorkflowInstanceId(workflowInstanceId);
    }

    private ApprovalResponseDto buildResponse(WorkflowInstance instance, int totalSteps, String message) {
        return ApprovalResponseDto.builder()
            .workflowInstanceId(instance.getId())
            .entityType(instance.getEntityType())
            .entityId(instance.getEntityId())
            .status(instance.getStatus())
            .currentStep(instance.getCurrentStep())
            .totalSteps(totalSteps)
            .message(message)
            .completedAt(instance.getCompletedAt())
            .build();
    }

    private void notifyApprover(WorkflowInstance instance, int stepNumber) {
        // Simplified - in production, lookup user by role
        notificationService.sendWorkflowNotification(
            instance,
            "approval-request",
            "Action Required: Pending Approval",
            stepNumber
        );
    }

    private void notifyFinalApproval(WorkflowInstance instance) {
        notificationService.sendWorkflowNotification(
            instance,
            "approval-approved",
            "Approval Completed Successfully",
            instance.getCurrentStep()
        );
    }

    private void notifyRejection(WorkflowInstance instance, UUID approverId, String comments) {
        notificationService.sendWorkflowNotification(
            instance,
            "approval-rejected",
            "Request Rejected",
            instance.getCurrentStep()
        );
    }
}
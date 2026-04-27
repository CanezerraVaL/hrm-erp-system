package com.hrm.erp.modules.workflow.controller;

import com.hrm.erp.modules.workflow.domain.ApprovalHistory;
import com.hrm.erp.modules.workflow.domain.WorkflowInstance;
import com.hrm.erp.modules.workflow.dto.ApprovalRequestDto;
import com.hrm.erp.modules.workflow.dto.ApprovalResponseDto;
import com.hrm.erp.modules.workflow.service.ApprovalService;
import com.hrm.erp.modules.workflow.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/workflow")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WorkflowController {

    private final WorkflowService workflowService;
    private final ApprovalService approvalService;

    @PostMapping("/instances")
    public ResponseEntity<WorkflowInstance> startWorkflow(
            @RequestParam String entityType,
            @RequestParam UUID entityId,
            @RequestParam UUID initiatedBy,
            @RequestParam String workflowType) {
        WorkflowInstance instance = workflowService.startWorkflow(
            entityType, entityId, initiatedBy, 
            com.hrm.erp.modules.workflow.enums.WorkflowType.valueOf(workflowType)
        );
        return ResponseEntity.ok(instance);
    }

    @GetMapping("/instances/{id}")
    public ResponseEntity<WorkflowInstance> getWorkflowInstance(@PathVariable UUID id) {
        return ResponseEntity.ok(workflowService.getPendingApprovals(null).stream()
            .filter(w -> w.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Instance not found")));
    }

    @GetMapping("/instances")
    public ResponseEntity<List<WorkflowInstance>> getAllInstances(
            @RequestParam(required = false) String status) {
        // Simplified - add filtering logic as needed
        return ResponseEntity.ok(workflowService.getPendingApprovals(null));
    }

    @PostMapping("/approvals/{id}/approve")
    public ResponseEntity<ApprovalResponseDto> approve(
            @PathVariable UUID id,
            @RequestParam UUID approverId,
            @RequestParam(required = false) String comments) {
        ApprovalRequestDto request = ApprovalRequestDto.builder()
            .workflowInstanceId(id)
            .approverId(approverId)
            .action("APPROVED")
            .comments(comments)
            .build();
        return ResponseEntity.ok(approvalService.approve(request, approverId));
    }

    @PostMapping("/approvals/{id}/reject")
    public ResponseEntity<ApprovalResponseDto> reject(
            @PathVariable UUID id,
            @RequestParam UUID approverId,
            @RequestParam(required = false) String comments) {
        ApprovalRequestDto request = ApprovalRequestDto.builder()
            .workflowInstanceId(id)
            .approverId(approverId)
            .action("REJECTED")
            .comments(comments)
            .build();
        return ResponseEntity.ok(approvalService.reject(request, approverId));
    }

    @GetMapping("/approvals/pending")
    public ResponseEntity<List<WorkflowInstance>> getPendingApprovals(
            @RequestParam UUID userId) {
        return ResponseEntity.ok(approvalService.getPendingApprovalsForUser(userId));
    }

    @GetMapping("/approvals/history/{entityId}")
    public ResponseEntity<List<ApprovalHistory>> getApprovalHistory(
            @PathVariable UUID entityId,
            @RequestParam String entityType) {
        return ResponseEntity.ok(approvalService.getHistoryForEntity(entityType, entityId));
    }
}
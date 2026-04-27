package com.hrm.erp.modules.leave.controller;

import com.hrm.erp.modules.leave.domain.LeaveRequest;
import com.hrm.erp.modules.leave.dto.ApplyLeaveRequestDTO;
import com.hrm.erp.modules.leave.dto.ApproveLeaveRequestDTO;
import com.hrm.erp.modules.leave.dto.LeaveBalanceDTO;
import com.hrm.erp.modules.leave.dto.LeaveResponseDTO;
import com.hrm.erp.modules.leave.service.LeaveService;
import com.hrm.erp.modules.workflow.domain.ApprovalHistory;
import com.hrm.erp.modules.workflow.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LeaveController {

    private final LeaveService leaveService;
    private final WorkflowService workflowService;

    @PostMapping("/apply")
    public ResponseEntity<LeaveRequest> applyLeave(
            @RequestBody ApplyLeaveRequestDTO dto,
            @RequestParam UUID employeeId) {
        LeaveRequest request = leaveService.applyLeave(employeeId, dto);
        return ResponseEntity.ok(request);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<LeaveRequest> approveLeave(
            @PathVariable UUID id,
            @RequestParam UUID reviewerId,
            @RequestBody ApproveLeaveRequestDTO dto) {
        LeaveRequest request = leaveService.approveLeave(id, reviewerId, dto);
        return ResponseEntity.ok(request);
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<LeaveRequest> rejectLeave(
            @PathVariable UUID id,
            @RequestParam UUID reviewerId,
            @RequestParam String comments) {
        LeaveRequest request = leaveService.rejectLeave(id, reviewerId, comments);
        return ResponseEntity.ok(request);
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveResponseDTO>> getEmployeeRequests(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(leaveService.getEmployeeRequests(employeeId));
    }

    @GetMapping("/balance/{employeeId}")
    public ResponseEntity<List<LeaveBalanceDTO>> getBalance(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(leaveService.getBalance(employeeId));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<LeaveRequest>> getPendingRequests() {
        return ResponseEntity.ok(leaveService.getPendingRequests());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaveRequest> getRequestById(@PathVariable UUID id) {
        return ResponseEntity.ok(leaveService.getRequestById(id));
    }

    @GetMapping("/{id}/approval-history")
    public ResponseEntity<List<ApprovalHistory>> getApprovalHistory(@PathVariable UUID id) {
        LeaveRequest request = leaveService.getRequestById(id);
        if (request.getWorkflowInstanceId() != null) {
            List<ApprovalHistory> history = workflowService.getApprovalHistory(request.getWorkflowInstanceId());
            return ResponseEntity.ok(history);
        }
        return ResponseEntity.ok(List.of());
    }
}
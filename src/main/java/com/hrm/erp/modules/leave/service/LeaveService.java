package com.hrm.erp.modules.leave.service;

import com.hrm.erp.modules.employee.domain.Employee;
import com.hrm.erp.modules.employee.repository.EmployeeRepository;
import com.hrm.erp.modules.leave.domain.*;
import com.hrm.erp.modules.leave.dto.*;
import com.hrm.erp.modules.leave.repository.*;
import com.hrm.erp.modules.workflow.domain.WorkflowInstance;
import com.hrm.erp.modules.workflow.enums.WorkflowType;
import com.hrm.erp.modules.workflow.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeRepository employeeRepository;
    private final WorkflowService workflowService;

    @Transactional
    public LeaveRequest applyLeave(UUID employeeId, ApplyLeaveRequestDTO dto) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
        if (days <= 0) throw new RuntimeException("Invalid date range");

        // ✅ FIX LINE 44: Now getLeaveType() exists in DTO
        LeaveRequest.LeaveType leaveType;
        try {
            String typeStr = dto.getLeaveType();
            if (typeStr == null || typeStr.trim().isEmpty()) {
                leaveType = LeaveRequest.LeaveType.ANNUAL;
            } else {
                leaveType = LeaveRequest.LeaveType.valueOf(typeStr.toUpperCase());
            }
        } catch (IllegalArgumentException e) {
            leaveType = LeaveRequest.LeaveType.ANNUAL;
        }

        LeaveRequest request = LeaveRequest.builder()
                .employee(employee)
                .leaveType(leaveType)
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .totalDays((int) days)
                .reason(dto.getReason())
                .status(LeaveRequest.LeaveStatus.PENDING)
                .build();

        LeaveRequest savedRequest = leaveRequestRepository.save(request);

        // Start Workflow for Approval
        try {
            WorkflowInstance workflow = workflowService.startWorkflow(
                "LEAVE_REQUEST",
                savedRequest.getId(),
                employeeId,
                WorkflowType.LEAVE
            );
            savedRequest.setWorkflowInstanceId(workflow.getId());
            savedRequest = leaveRequestRepository.save(savedRequest);
            log.info("Workflow started for leave request: {}", savedRequest.getId());
        } catch (Exception e) {
            log.warn("Workflow initiation failed (leave request still valid): {}", e.getMessage());
        }

        return savedRequest;
    }

    @Transactional
    public LeaveRequest approveLeave(UUID requestId, UUID reviewerId, ApproveLeaveRequestDTO dto) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if (!request.getStatus().equals(LeaveRequest.LeaveStatus.PENDING)) {
            throw new RuntimeException("Request already processed. Current status: " + request.getStatus());
        }

        Employee reviewer = employeeRepository.findById(reviewerId)
                .orElseThrow(() -> new RuntimeException("Reviewer not found"));

        // Process through Workflow Engine (if workflow exists)
        if (request.getWorkflowInstanceId() != null) {
            try {
                workflowService.processApproval(
                    request.getWorkflowInstanceId(),
                    reviewerId,
                    dto.getStatus(),
                    dto.getComments()
                );
                log.info("Workflow approval processed for leave: {}", requestId);
            } catch (Exception e) {
                log.warn("Workflow approval failed (leave status still updated): {}", e.getMessage());
            }
        }

        request.setReviewedBy(reviewer);
        request.setReviewedAt(ZonedDateTime.now());
        request.setReviewComments(dto.getComments());

        if ("APPROVED".equalsIgnoreCase(dto.getStatus())) {
            request.setStatus(LeaveRequest.LeaveStatus.APPROVED);
            updateBalance(request.getEmployee().getId(), request.getLeaveType(), request.getTotalDays(), true);
        } else if ("REJECTED".equalsIgnoreCase(dto.getStatus())) {
            request.setStatus(LeaveRequest.LeaveStatus.REJECTED);
        }

        return leaveRequestRepository.save(request);
    }

    @Transactional
    public LeaveRequest rejectLeave(UUID requestId, UUID reviewerId, String comments) {
        ApproveLeaveRequestDTO dto = new ApproveLeaveRequestDTO();
        dto.setStatus("REJECTED");
        dto.setComments(comments);
        return approveLeave(requestId, reviewerId, dto);
    }

    private void updateBalance(UUID employeeId, LeaveRequest.LeaveType leaveType, int days, boolean deduct) {
        int currentYear = LocalDate.now().getYear();
        
        List<LeaveBalance> balances = leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, currentYear);
        LeaveBalance balance = null;
        if (!balances.isEmpty()) {
            balance = balances.get(0);
        }

        if (balance == null) {
            balance = new LeaveBalance();
            Employee emp = employeeRepository.getReferenceById(employeeId);
            balance.setEmployee(emp);
            balance.setYear(currentYear);
            balance.setTotalAllocated(20);
            balance.setUsedDays(0);
            balance.setRemainingDays(20);
        }

        if (deduct) {
            balance.setUsedDays(balance.getUsedDays() + days);
            balance.setRemainingDays(balance.getRemainingDays() - days);
        }

        leaveBalanceRepository.save(balance);
    }

    public List<LeaveBalanceDTO> getBalance(UUID employeeId) {
        int currentYear = LocalDate.now().getYear();
        List<LeaveBalance> balances = leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, currentYear);

        return balances.stream().map(b -> {
            LeaveBalanceDTO dto = new LeaveBalanceDTO();
            dto.setLeaveTypeId(b.getId());
            dto.setLeaveTypeName("ANNUAL");
            dto.setYear(b.getYear());
            dto.setTotalAllocated(b.getTotalAllocated());
            dto.setUsedDays(b.getUsedDays());
            dto.setRemainingDays(b.getRemainingDays());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<LeaveResponseDTO> getEmployeeRequests(UUID employeeId) {
        List<LeaveRequest> requests = leaveRequestRepository.findByEmployeeId(employeeId);
        return requests.stream().map(r -> {
            LeaveResponseDTO dto = new LeaveResponseDTO();
            dto.setId(r.getId());
            dto.setEmployeeName(r.getEmployee().getFirstName());
            dto.setLeaveTypeName(r.getLeaveType().name());
            dto.setStartDate(r.getStartDate());
            dto.setEndDate(r.getEndDate());
            dto.setTotalDays(r.getTotalDays());
            dto.setStatus(r.getStatus().name());
            dto.setAppliedAt(r.getAppliedAt());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<LeaveRequest> getPendingRequests() {
        return leaveRequestRepository.findByStatus(LeaveRequest.LeaveStatus.PENDING);
    }

    public LeaveRequest getRequestById(UUID id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));
    }
}
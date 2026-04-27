package com.hrm.erp.modules.shift.controller;

import com.hrm.erp.modules.shift.domain.EmployeeShift;
import com.hrm.erp.modules.shift.dto.EmployeeShiftAssignmentRequest;
import com.hrm.erp.modules.shift.dto.ShiftRequest;
import com.hrm.erp.modules.shift.dto.ShiftResponse;
import com.hrm.erp.modules.shift.service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shifts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ShiftController {

    private final ShiftService shiftService;

    /**
     * Create a new shift (Admin only)
     */
    @PostMapping
    public ResponseEntity<ShiftResponse> createShift(
            @Valid @RequestBody ShiftRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        // In production, get actual user ID from security context
        ShiftResponse response = shiftService.createShift(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all shifts
     */
    @GetMapping
    public ResponseEntity<List<ShiftResponse>> getAllShifts() {
        List<ShiftResponse> shifts = shiftService.getAllShifts();
        return ResponseEntity.ok(shifts);
    }

    /**
     * Get shift by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ShiftResponse> getShiftById(@PathVariable UUID id) {
        ShiftResponse response = shiftService.getShiftById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Assign shift to employee (Admin/HR only)
     */
    @PostMapping("/assign")
    public ResponseEntity<EmployeeShift> assignShiftToEmployee(
            @Valid @RequestBody EmployeeShiftAssignmentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        // TODO: Get actual user ID from security context
        UUID assignedByUserId = UUID.randomUUID(); // Placeholder
        EmployeeShift assignment = shiftService.assignShiftToEmployee(request, assignedByUserId);
        return ResponseEntity.ok(assignment);
    }

    /**
     * Get active shift for employee on specific date
     */
    @GetMapping("/employee/{employeeId}/date/{date}")
    public ResponseEntity<EmployeeShift> getActiveShiftForEmployee(
            @PathVariable UUID employeeId,
            @PathVariable LocalDate date) {
        EmployeeShift employeeShift = shiftService.getActiveShiftForEmployee(employeeId, date);
        return ResponseEntity.ok(employeeShift);
    }
}
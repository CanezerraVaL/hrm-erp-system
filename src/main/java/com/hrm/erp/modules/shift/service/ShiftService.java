package com.hrm.erp.modules.shift.service;

import com.hrm.erp.modules.shift.domain.Shift;
import com.hrm.erp.modules.shift.domain.EmployeeShift;
import com.hrm.erp.modules.shift.dto.ShiftRequest;
import com.hrm.erp.modules.shift.dto.ShiftResponse;
import com.hrm.erp.modules.shift.dto.EmployeeShiftAssignmentRequest;
import com.hrm.erp.modules.shift.repository.ShiftRepository;
import com.hrm.erp.modules.shift.repository.EmployeeShiftRepository;
import com.hrm.erp.modules.employee.domain.Employee;
import com.hrm.erp.modules.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final EmployeeShiftRepository employeeShiftRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public ShiftResponse createShift(ShiftRequest request) {
        if (shiftRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Shift code already exists: " + request.getCode());
        }

        Shift shift = Shift.builder()
            .name(request.getName())
            .code(request.getCode())
            .startTime(request.getStartTime())
            .endTime(request.getEndTime())
            .gracePeriodMinutes(request.getGracePeriodMinutes())
            .isActive(request.getIsActive())
            .build();

        Shift saved = shiftRepository.save(shift);
        return toResponse(saved);
    }

    public List<ShiftResponse> getAllShifts() {
        return shiftRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    public ShiftResponse getShiftById(UUID id) {
        Shift shift = shiftRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Shift not found with ID: " + id));
        return toResponse(shift);
    }

    @Transactional
    public EmployeeShift assignShiftToEmployee(EmployeeShiftAssignmentRequest request, UUID assignedByUserId) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
            .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        
        Shift shift = shiftRepository.findById(request.getShiftId())
            .orElseThrow(() -> new IllegalArgumentException("Shift not found"));
        
        Employee assignedBy = employeeRepository.findById(assignedByUserId)
            .orElseThrow(() -> new IllegalArgumentException("Assigning user not found"));

        // Check if assignment already exists for this date
        if (employeeShiftRepository.existsByEmployeeIdAndEffectiveFrom(
                request.getEmployeeId(), request.getEffectiveFrom())) {
            throw new IllegalArgumentException("Shift already assigned for this date");
        }

        EmployeeShift employeeShift = EmployeeShift.builder()
            .employee(employee)
            .shift(shift)
            .effectiveFrom(request.getEffectiveFrom())
            .effectiveTo(request.getEffectiveTo())
            .assignedBy(assignedBy)
            .build();

        return employeeShiftRepository.save(employeeShift);
    }

    public EmployeeShift getActiveShiftForEmployee(UUID employeeId, LocalDate date) {
        return employeeShiftRepository.findActiveShiftForEmployee(employeeId, date)
            .orElseThrow(() -> new IllegalArgumentException("No active shift found for employee on this date"));
    }

    private ShiftResponse toResponse(Shift shift) {
        return ShiftResponse.builder()
            .id(shift.getId())
            .name(shift.getName())
            .code(shift.getCode())
            .startTime(shift.getStartTime())
            .endTime(shift.getEndTime())
            .gracePeriodMinutes(shift.getGracePeriodMinutes())
            .isActive(shift.getIsActive())
            .createdAt(shift.getCreatedAt())
            .build();
    }
}
package com.hrm.erp.modules.employee.controller;

import com.hrm.erp.common.dto.ApiResponse;
import com.hrm.erp.modules.employee.dto.CreateEmployeeRequest;
import com.hrm.erp.modules.employee.dto.EmployeeDTO;
import com.hrm.erp.modules.employee.dto.UpdateEmployeeRequest;
import com.hrm.erp.modules.employee.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'HR', 'MANAGER')")
    @Operation(summary = "Get All Employees")
    public ResponseEntity<ApiResponse<Page<EmployeeDTO>>> getAllEmployees(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getAllEmployees(pageable)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'HR', 'MANAGER', 'EMP')")
    @Operation(summary = "Get Employee by ID")
    public ResponseEntity<ApiResponse<EmployeeDTO>> getEmployee(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeeById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'HR')")
    @Operation(summary = "Create New Employee")
    public ResponseEntity<ApiResponse<EmployeeDTO>> createEmployee(
            @Valid @RequestBody CreateEmployeeRequest request) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.createEmployee(request)));
    }

    // ✅ ADDED: Update Employee Endpoint
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'HR')")
    @Operation(summary = "Update Employee Details")
    public ResponseEntity<ApiResponse<EmployeeDTO>> updateEmployee(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEmployeeRequest request,
            @RequestHeader("X-User-Id") UUID currentUserId) {
        EmployeeDTO updated = employeeService.updateEmployee(id, request, currentUserId);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'HR')")
    @Operation(summary = "Deactivate Employee")
    public ResponseEntity<ApiResponse<Void>> deactivateEmployee(@PathVariable UUID id) {
        employeeService.deactivateEmployee(id);
        return ResponseEntity.ok(ApiResponse.<Void>success("Employee deactivated successfully"));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'HR')")
    @Operation(summary = "Activate Employee")
    public ResponseEntity<ApiResponse<Void>> activateEmployee(@PathVariable UUID id) {
        employeeService.activateEmployee(id);
        return ResponseEntity.ok(ApiResponse.<Void>success("Employee activated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Delete Employee")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable UUID id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.<Void>success("Employee deleted successfully"));
    }
}
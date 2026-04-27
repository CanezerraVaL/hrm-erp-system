package com.hrm.erp.modules.employee.dto;

import java.time.Instant;
import java.util.UUID;

public record EmployeeDTO(
    UUID id,
    String employeeCode,
    String email,
    String firstName,
    String lastName,
    String phone,
    String departmentName,
    String designationTitle,
    String roleName,
    String status,
    Instant createdAt,
    Instant updatedAt
) {
    // ✅ Constructor for backward compatibility
    public EmployeeDTO(UUID id, String employeeCode, String email, String firstName, 
                       String lastName, String phone, String departmentName, 
                       String designationTitle, String roleName, String status) {
        this(id, employeeCode, email, firstName, lastName, phone, departmentName, 
             designationTitle, roleName, status, null, null);
    }
}
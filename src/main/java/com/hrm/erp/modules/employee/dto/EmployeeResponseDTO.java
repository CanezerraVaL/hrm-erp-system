package com.hrm.erp.modules.employee.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class EmployeeResponseDTO {
    private UUID id;
    private String employeeId; // Public ID
    private String firstName;
    private String lastName;
    private String email;
    // Phone excluded for PII security in list view, or masked
    private String maskedPhone; 
    private LocalDate joiningDate;
    private String departmentName;
    private String designationTitle;
    private String status;
}
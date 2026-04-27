package com.hrm.erp.modules.employee.dto;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record CreateEmployeeRequest(
    
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must be less than 100 characters")
    String firstName,
    
    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must be less than 100 characters")
    String lastName,
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email,
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$", 
             message = "Password must contain uppercase, lowercase, number and special character")
    String password,
    
    @Size(max = 20, message = "Phone must be less than 20 characters")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Invalid phone number format")
    String phone,
    
    @NotNull(message = "Role is required")
    UUID roleId,
    
    @NotNull(message = "Department is required")
    UUID departmentId,
    
    @NotNull(message = "Designation is required")
    UUID designationId
) {}
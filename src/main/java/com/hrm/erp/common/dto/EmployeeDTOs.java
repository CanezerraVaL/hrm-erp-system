package com.hrm.erp.common.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public class EmployeeDTOs {
    public record EmployeeResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        Set<String> roles,
        Boolean isActive
    ) {}

    public record CreateEmployeeRequest(
        @NotBlank @Email String email,
        @NotBlank String password,
        @NotBlank String firstName,
        @NotBlank String lastName,
        Set<String> roles
    ) {}

    public record UpdateEmployeeRequest(
        String firstName,
        String lastName,
        Boolean isActive
    ) {}
}
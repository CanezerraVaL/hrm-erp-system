package com.hrm.erp.modules.employee.dto;

import java.util.UUID;

public record UpdateEmployeeRequest(
    String firstName,
    String lastName,
    String phone,
    UUID roleId,
    UUID departmentId,
    UUID designationId
) {}
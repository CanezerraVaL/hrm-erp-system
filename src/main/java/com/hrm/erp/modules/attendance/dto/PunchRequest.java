package com.hrm.erp.modules.attendance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.UUID;

@Data
public class PunchRequest {
    
    @NotNull(message = "Employee ID is required")
    private UUID employeeId;
    
    private String deviceInfo;
    
    // IP Address will be captured from request header automatically
    // This field is optional if you want to override
    private String ipAddress;
}
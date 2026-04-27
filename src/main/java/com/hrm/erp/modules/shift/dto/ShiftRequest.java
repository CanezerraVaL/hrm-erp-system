package com.hrm.erp.modules.shift.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;
import java.time.LocalTime;

@Data
public class ShiftRequest {
    
    @NotBlank(message = "Shift name is required")
    private String name;
    
    @NotBlank(message = "Shift code is required")
    private String code;
    
    @NotNull(message = "Start time is required")
    private LocalTime startTime;
    
    @NotNull(message = "End time is required")
    private LocalTime endTime;
    
    @Min(value = 0, message = "Grace period cannot be negative")
    private Integer gracePeriodMinutes = 0;
    
    private Boolean isActive = true;
}
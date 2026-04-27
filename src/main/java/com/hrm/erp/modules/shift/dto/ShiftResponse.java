package com.hrm.erp.modules.shift.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalTime;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class ShiftResponse {
    private UUID id;
    private String name;
    private String code;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer gracePeriodMinutes;
    private Boolean isActive;
    private Instant createdAt;
}
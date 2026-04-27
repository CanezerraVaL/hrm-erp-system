package com.hrm.erp.modules.attendance.dto;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class PunchResponse {
    private UUID attendanceId;
    private UUID employeeId;
    private String employeeName;
    private Instant punchTime;
    private String type; // PUNCH_IN or PUNCH_OUT
    private String status;
    private String message;
}
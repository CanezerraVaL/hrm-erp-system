package com.hrm.erp.modules.attendance.dto;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class AttendanceStatusResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private LocalDate attendanceDate;
    private Instant punchInTime;
    private Instant punchOutTime;
    private String status;
    private Integer lateMinutes;
    private Integer workDurationMinutes;
    private String shiftName;
}
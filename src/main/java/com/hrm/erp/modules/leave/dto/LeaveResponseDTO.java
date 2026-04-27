package com.hrm.erp.modules.leave.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.UUID;

@Data
public class LeaveResponseDTO {
    private UUID id;
    private String employeeName;
    private String leaveTypeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalDays;
    private String status;
    private ZonedDateTime appliedAt;
}
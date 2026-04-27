package com.hrm.erp.modules.leave.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplyLeaveRequestDTO {
    private String leaveType;      // ✅ REQUIRED: "ANNUAL", "SICK", "CASUAL", etc.
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
}
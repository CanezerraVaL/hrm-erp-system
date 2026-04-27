package com.hrm.erp.modules.leave.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class LeaveBalanceDTO {
    private UUID leaveTypeId;
    private String leaveTypeName;
    private Integer year;
    private Integer totalAllocated;
    private Integer usedDays;
    private Integer remainingDays;
}
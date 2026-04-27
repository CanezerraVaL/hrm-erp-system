package com.hrm.erp.modules.report.dto;

import lombok.Data;
import java.time.YearMonth;
import java.util.UUID;  // ✅ ADD THIS IMPORT

@Data
public class MonthlyAttendanceReportDTO {
    private YearMonth month;
    private UUID employeeId;
    private String employeeName;
    private long totalPresent;
    private long totalAbsent;
    private long totalLate;
    private long totalLeaves;
    private double attendancePercentage;

    // ✅ Constructor with all parameters
    public MonthlyAttendanceReportDTO(YearMonth month, UUID employeeId, String employeeName, 
                                      long present, long absent, long late, long leaves) {
        this.month = month;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.totalPresent = present;
        this.totalAbsent = absent;
        this.totalLate = late;
        this.totalLeaves = leaves;
        
        long totalDays = present + absent + late; 
        if (totalDays > 0) {
            this.attendancePercentage = ((double) present / totalDays) * 100;
        } else {
            this.attendancePercentage = 0.0;
        }
    }
}
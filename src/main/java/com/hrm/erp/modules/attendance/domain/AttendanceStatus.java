package com.hrm.erp.modules.attendance.domain;

public enum AttendanceStatus {
    PENDING,    // Record created but not finalized
    PRESENT,    // Punch In & Out completed on time
    LATE,       // Punch In after grace period
    ABSENT,     // No record found for the day
    HALF_DAY,   // Worked less than half shift
    LEAVE       // Approved leave
}
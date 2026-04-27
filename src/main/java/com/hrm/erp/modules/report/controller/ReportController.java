package com.hrm.erp.modules.report.controller;

import com.hrm.erp.modules.report.dto.MonthlyAttendanceReportDTO;
import com.hrm.erp.modules.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.UUID;  // ✅ Ensure this import exists

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/attendance/monthly")
    public MonthlyAttendanceReportDTO getMonthlyReport(
            @RequestParam UUID employeeId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return reportService.getMonthlyAttendance(employeeId, month);
    }
}
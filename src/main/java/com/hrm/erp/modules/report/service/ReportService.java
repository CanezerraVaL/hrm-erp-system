package com.hrm.erp.modules.report.service;

// FIX: Use AttendanceRepository (Day 8), not AttendanceRecordRepository
import com.hrm.erp.modules.attendance.domain.AttendanceRecord;
import com.hrm.erp.modules.attendance.repository.AttendanceRepository;
import com.hrm.erp.modules.employee.domain.Employee;
import com.hrm.erp.modules.employee.repository.EmployeeRepository;
import com.hrm.erp.modules.leave.domain.LeaveRequest;
import com.hrm.erp.modules.leave.repository.LeaveRequestRepository;
import com.hrm.erp.modules.report.dto.MonthlyAttendanceReportDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReportService {

    // FIX: Use AttendanceRepository
    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;

    public MonthlyAttendanceReportDTO getMonthlyAttendance(UUID employeeId, YearMonth month) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        // FIX: Use correct method name from Day 8 AttendanceRepository
        List<AttendanceRecord> records = attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetween(employeeId, start, end);

        // FIX: Check actual field name in AttendanceRecord (status vs getAttendanceStatus())
        long present = records.stream().filter(r -> "PRESENT".equals(r.getStatus())).count();
        long absent = records.stream().filter(r -> "ABSENT".equals(r.getStatus())).count();
        long late = records.stream().filter(r -> "LATE".equals(r.getStatus())).count();

        // 2. Get Approved Leaves in this month
        List<LeaveRequest> leaves = leaveRequestRepository.findByEmployeeId(employeeId).stream()
                .filter(l -> l.getStatus() == LeaveRequest.LeaveStatus.APPROVED)
                .filter(l -> !l.getStartDate().isAfter(end) && !l.getEndDate().isBefore(start))
                .toList();
        
        long totalLeaves = leaves.stream().mapToInt(LeaveRequest::getTotalDays).sum();

        return new MonthlyAttendanceReportDTO(month, employeeId, employee.getFirstName(), present, absent, late, totalLeaves);
    }
}
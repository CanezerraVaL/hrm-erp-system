package com.hrm.erp.modules.attendance.service;

import com.hrm.erp.modules.attendance.domain.AttendanceRecord;
import com.hrm.erp.modules.attendance.domain.AttendanceStatus;
import com.hrm.erp.modules.attendance.dto.PunchRequest;
import com.hrm.erp.modules.attendance.dto.PunchResponse;
import com.hrm.erp.modules.attendance.dto.AttendanceStatusResponse;
import com.hrm.erp.modules.attendance.repository.AttendanceRepository;
import com.hrm.erp.modules.shift.domain.Shift;
import com.hrm.erp.modules.shift.domain.EmployeeShift;
import com.hrm.erp.modules.shift.service.ShiftService;
import com.hrm.erp.modules.employee.domain.Employee;
import com.hrm.erp.modules.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final ShiftService shiftService;

    @Transactional
    public PunchResponse punchIn(PunchRequest request, String clientIp, String userAgent) {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        
        // Check if already punched in today
        if (attendanceRepository.countPunchInForDay(request.getEmployeeId(), today) > 0) {
            throw new IllegalStateException("Employee has already punched in today");
        }

        Employee employee = employeeRepository.findById(request.getEmployeeId())
            .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        // Get employee's shift for today
        Shift shift = null;
        try {
            // ✅ FIXED: Get EmployeeShift first, then extract Shift from it
            EmployeeShift employeeShift = shiftService.getActiveShiftForEmployee(request.getEmployeeId(), today);
            shift = employeeShift.getShift();
        } catch (IllegalArgumentException e) {
            // No shift assigned - allow punch in but mark as no shift
        }

        Instant punchInTime = Instant.now();
        String ipAddress = request.getIpAddress() != null ? request.getIpAddress() : clientIp;

        AttendanceRecord record = AttendanceRecord.builder()
            .employee(employee)
            .attendanceDate(today)
            .punchInTime(punchInTime)
            .punchInIp(ipAddress)
            .deviceInfo(userAgent)
            .status(AttendanceStatus.PENDING)
            .lateMinutes(0)
            .workDurationMinutes(0)
            .build();

        // Calculate late status if shift exists
        if (shift != null) {
            record = calculateLateStatus(record, shift, punchInTime);
        }

        AttendanceRecord saved = attendanceRepository.save(record);

        return PunchResponse.builder()
            .attendanceId(saved.getId())
            .employeeId(employee.getId())
            .employeeName(employee.getFirstName() + " " + employee.getLastName())
            .punchTime(punchInTime)
            .type("PUNCH_IN")
            .status(saved.getStatus().name())
            .message("Punch In successful")
            .build();
    }

    @Transactional
    public PunchResponse punchOut(PunchRequest request, String clientIp, String userAgent) {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        
        AttendanceRecord record = attendanceRepository.findByEmployeeIdAndAttendanceDate(
                request.getEmployeeId(), today)
            .orElseThrow(() -> new IllegalStateException("No punch-in record found for today. Please punch in first."));

        if (record.getPunchOutTime() != null) {
            throw new IllegalStateException("Employee has already punched out today");
        }

        Instant punchOutTime = Instant.now();
        String ipAddress = request.getIpAddress() != null ? request.getIpAddress() : clientIp;

        record.setPunchOutTime(punchOutTime);
        record.setPunchOutIp(ipAddress);

        // Calculate work duration
        if (record.getPunchInTime() != null) {
            long durationMinutes = Duration.between(record.getPunchInTime(), punchOutTime).toMinutes();
            record.setWorkDurationMinutes((int) durationMinutes);
        }

        // Update status to PRESENT if was PENDING
        if (record.getStatus() == AttendanceStatus.PENDING) {
            record.setStatus(AttendanceStatus.PRESENT);
        } else if (record.getStatus() == AttendanceStatus.LATE) {
            // Keep LATE status
        }

        AttendanceRecord saved = attendanceRepository.save(record);

        return PunchResponse.builder()
            .attendanceId(saved.getId())
            .employeeId(request.getEmployeeId())
            .employeeName(record.getEmployee().getFirstName() + " " + record.getEmployee().getLastName())
            .punchTime(punchOutTime)
            .type("PUNCH_OUT")
            .status(saved.getStatus().name())
            .message("Punch Out successful")
            .build();
    }

    public AttendanceStatusResponse getAttendanceStatus(UUID employeeId, LocalDate date) {
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        AttendanceRecord record = attendanceRepository.findByEmployeeIdAndAttendanceDate(employeeId, date)
            .orElse(null);

        String shiftName = null;
        try {
            // ✅ FIXED: Get EmployeeShift first, then extract Shift from it
            EmployeeShift employeeShift = shiftService.getActiveShiftForEmployee(employeeId, date);
            shiftName = employeeShift.getShift().getName();
        } catch (Exception e) {
            shiftName = "No Shift Assigned";
        }

        if (record == null) {
            // No record = Absent (for past dates)
            if (date.isBefore(LocalDate.now(ZoneId.systemDefault()))) {
                return AttendanceStatusResponse.builder()
                    .employeeId(employeeId)
                    .employeeName(employee.getFirstName() + " " + employee.getLastName())
                    .attendanceDate(date)
                    .status("ABSENT")
                    .shiftName(shiftName)
                    .build();
            }
            // Today - no record yet
            return AttendanceStatusResponse.builder()
                .employeeId(employeeId)
                .employeeName(employee.getFirstName() + " " + employee.getLastName())
                .attendanceDate(date)
                .status("NOT_PUNCHED")
                .shiftName(shiftName)
                .build();
        }

        return AttendanceStatusResponse.builder()
            .id(record.getId())
            .employeeId(employee.getId())
            .employeeName(employee.getFirstName() + " " + employee.getLastName())
            .attendanceDate(record.getAttendanceDate())
            .punchInTime(record.getPunchInTime())
            .punchOutTime(record.getPunchOutTime())
            .status(record.getStatus().name())
            .lateMinutes(record.getLateMinutes())
            .workDurationMinutes(record.getWorkDurationMinutes())
            .shiftName(shiftName)
            .build();
    }

    private AttendanceRecord calculateLateStatus(AttendanceRecord record, Shift shift, Instant punchInTime) {
        LocalDate date = record.getAttendanceDate();
        
        // Combine date with shift start time
        LocalTime shiftStart = shift.getStartTime();
        ZonedDateTime shiftStartDateTime = ZonedDateTime.of(date, shiftStart, ZoneId.systemDefault());
        
        // Add grace period
        ZonedDateTime gracePeriodEnd = shiftStartDateTime.plusMinutes(shift.getGracePeriodMinutes());
        
        Instant punchInInstant = punchInTime.atZone(ZoneId.systemDefault()).toInstant();
        Instant graceEndInstant = gracePeriodEnd.toInstant();
        
        if (punchInInstant.isAfter(graceEndInstant)) {
            record.setStatus(AttendanceStatus.LATE);
            long lateMinutes = Duration.between(graceEndInstant, punchInInstant).toMinutes();
            record.setLateMinutes((int) lateMinutes);
        } else {
            record.setStatus(AttendanceStatus.PRESENT);
            record.setLateMinutes(0);
        }
        
        return record;
    }
}
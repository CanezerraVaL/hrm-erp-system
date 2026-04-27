package com.hrm.erp.modules.attendance.controller;

import com.hrm.erp.modules.attendance.dto.AttendanceStatusResponse;
import com.hrm.erp.modules.attendance.dto.PunchRequest;
import com.hrm.erp.modules.attendance.dto.PunchResponse;
import com.hrm.erp.modules.attendance.service.AttendanceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AttendanceController {

    private final AttendanceService attendanceService;

    /**
     * Punch In - Employee clocks in for the day
     */
    @PostMapping("/punch-in")
    public ResponseEntity<PunchResponse> punchIn(
            @Valid @RequestBody PunchRequest request,
            HttpServletRequest httpRequest) {
        
        String clientIp = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        PunchResponse response = attendanceService.punchIn(request, clientIp, userAgent);
        return ResponseEntity.ok(response);
    }

    /**
     * Punch Out - Employee clocks out for the day
     */
    @PostMapping("/punch-out")
    public ResponseEntity<PunchResponse> punchOut(
            @Valid @RequestBody PunchRequest request,
            HttpServletRequest httpRequest) {
        
        String clientIp = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        PunchResponse response = attendanceService.punchOut(request, clientIp, userAgent);
        return ResponseEntity.ok(response);
    }

    /**
     * Get attendance status for employee on specific date
     */
    @GetMapping("/status/{employeeId}/date/{date}")
    public ResponseEntity<AttendanceStatusResponse> getAttendanceStatus(
            @PathVariable UUID employeeId,
            @PathVariable LocalDate date) {
        
        AttendanceStatusResponse response = attendanceService.getAttendanceStatus(employeeId, date);
        return ResponseEntity.ok(response);
    }

    /**
     * Get today's attendance status for employee
     */
    @GetMapping("/status/{employeeId}/today")
    public ResponseEntity<AttendanceStatusResponse> getTodayAttendanceStatus(
            @PathVariable UUID employeeId) {
        
        LocalDate today = LocalDate.now();
        AttendanceStatusResponse response = attendanceService.getAttendanceStatus(employeeId, today);
        return ResponseEntity.ok(response);
    }

    /**
     * Helper method to extract client IP address
     */
    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
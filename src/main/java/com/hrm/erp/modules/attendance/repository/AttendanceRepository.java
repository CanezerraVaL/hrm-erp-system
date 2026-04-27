package com.hrm.erp.modules.attendance.repository;

import com.hrm.erp.modules.attendance.domain.AttendanceRecord;
import com.hrm.erp.modules.attendance.domain.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceRepository extends JpaRepository<AttendanceRecord, UUID> {
    
    Optional<AttendanceRecord> findByEmployeeIdAndAttendanceDate(
        UUID employeeId, 
        LocalDate attendanceDate
    );
    
    List<AttendanceRecord> findByEmployeeIdAndAttendanceDateBetween(
        UUID employeeId,
        LocalDate startDate,
        LocalDate endDate
    );
    
    List<AttendanceRecord> findByAttendanceDateAndStatus(
        LocalDate attendanceDate,
        AttendanceStatus status
    );
    
    @Query("SELECT COUNT(a) FROM AttendanceRecord a " +
           "WHERE a.employee.id = :employeeId " +
           "AND a.attendanceDate = :date " +
           "AND a.punchInTime IS NOT NULL")
    long countPunchInForDay(@Param("employeeId") UUID employeeId, @Param("date") LocalDate date);
}
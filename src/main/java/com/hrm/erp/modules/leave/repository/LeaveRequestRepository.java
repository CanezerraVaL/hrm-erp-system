package com.hrm.erp.modules.leave.repository;

import com.hrm.erp.modules.leave.domain.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {
    List<LeaveRequest> findByStatus(LeaveRequest.LeaveStatus status);
    List<LeaveRequest> findByEmployeeId(UUID employeeId);
    List<LeaveRequest> findByEmployeeIdAndStatus(UUID employeeId, LeaveRequest.LeaveStatus status);

    @Query("SELECT COALESCE(SUM(l.totalDays), 0) FROM LeaveRequest l " +
           "WHERE l.employee.id = :employeeId " +
           "AND l.status = 'APPROVED' " +
           "AND l.leaveType = 'UNPAID' " +
           "AND ((l.startDate BETWEEN :start AND :end) OR (l.endDate BETWEEN :start AND :end))")
    int countUnpaidLeaves(@Param("employeeId") UUID employeeId, 
                          @Param("start") LocalDate start, 
                          @Param("end") LocalDate end);
}
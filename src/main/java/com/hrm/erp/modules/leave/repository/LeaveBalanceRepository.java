package com.hrm.erp.modules.leave.repository;

import com.hrm.erp.modules.leave.domain.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.Optional;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, UUID> {
    
    // Find balance for a specific employee, leave type, and year
    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeIdAndYear(UUID employeeId, UUID leaveTypeId, Integer year);
    
    // Find all balances for an employee in a specific year
    java.util.List<LeaveBalance> findByEmployeeIdAndYear(UUID employeeId, Integer year);
}
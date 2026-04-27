package com.hrm.erp.modules.salary.repository;

import com.hrm.erp.modules.salary.domain.PayrollSlip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PayrollSlipRepository extends JpaRepository<PayrollSlip, UUID> {
    
    boolean existsByEmployeeIdAndMonthAndYear(UUID employeeId, int month, int year);
    
    List<PayrollSlip> findByEmployeeIdOrderByYearDescMonthDesc(UUID employeeId);
    
    // ✅ ADDED: For Bank Export
    List<PayrollSlip> findByMonthAndYear(Integer month, Integer year);
}
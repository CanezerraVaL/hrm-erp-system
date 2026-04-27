package com.hrm.erp.modules.salary.repository;

import com.hrm.erp.modules.salary.domain.SalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SalaryStructureRepository extends JpaRepository<SalaryStructure, UUID> {
    
    // Find the latest active salary structure for an employee
    Optional<SalaryStructure> findTopByEmployeeIdAndIsActiveTrueOrderByEffectiveFromDesc(UUID employeeId);
    
    // Find all active structures (for bulk payroll generation)
    List<SalaryStructure> findAllByIsActiveTrue();
    
    // ✅ NEW: Find all structures for an employee (for Controller)
    List<SalaryStructure> findAllByEmployeeId(UUID employeeId);
}
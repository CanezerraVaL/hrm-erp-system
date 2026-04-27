package com.hrm.erp.modules.shift.repository;

import com.hrm.erp.modules.shift.domain.EmployeeShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeShiftRepository extends JpaRepository<EmployeeShift, UUID> {
    
    @Query("SELECT es FROM EmployeeShift es " +
           "WHERE es.employee.id = :employeeId " +
           "AND es.effectiveFrom <= :date " +
           "AND (es.effectiveTo IS NULL OR es.effectiveTo >= :date) " +
           "ORDER BY es.effectiveFrom DESC")
    Optional<EmployeeShift> findActiveShiftForEmployee(
        @Param("employeeId") UUID employeeId,
        @Param("date") LocalDate date
    );
    
    boolean existsByEmployeeIdAndEffectiveFrom(UUID employeeId, LocalDate effectiveFrom);
}
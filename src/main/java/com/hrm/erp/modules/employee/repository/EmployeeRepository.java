package com.hrm.erp.modules.employee.repository;

import com.hrm.erp.modules.employee.domain.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByEmployeeCode(String employeeCode);
    Boolean existsByEmail(String email);
    Boolean existsByEmployeeCode(String employeeCode);
    
    // ✅ Soft delete aware - @SQLRestriction handles this automatically
    // But explicit method for clarity
    @Query("SELECT e FROM Employee e WHERE e.isDeleted = false OR e.isDeleted IS NULL")
    Page<Employee> findAllActive(Pageable pageable);
}
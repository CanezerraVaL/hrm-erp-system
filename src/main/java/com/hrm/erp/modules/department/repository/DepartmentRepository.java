package com.hrm.erp.modules.department.repository;

// ✅ FIXED: Import Department from domain package to match Employee entity
import com.hrm.erp.modules.employee.domain.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    Optional<Department> findByCode(String code);
    Boolean existsByCode(String code);
}
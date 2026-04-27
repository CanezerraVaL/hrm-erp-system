package com.hrm.erp.modules.designation.repository;

// ✅ FIXED: Import Designation from domain package to match Employee entity
import com.hrm.erp.modules.employee.domain.Designation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DesignationRepository extends JpaRepository<Designation, UUID> {
    Optional<Designation> findByTitle(String title);
    Boolean existsByTitle(String title);
}
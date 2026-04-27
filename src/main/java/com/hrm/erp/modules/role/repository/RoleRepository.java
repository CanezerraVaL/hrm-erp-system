package com.hrm.erp.modules.role.repository;

// ✅ FIXED: Import Role from domain package to match Employee entity
import com.hrm.erp.modules.employee.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByName(String name);
    Optional<Role> findByCode(String code);
    Boolean existsByCode(String code);
}
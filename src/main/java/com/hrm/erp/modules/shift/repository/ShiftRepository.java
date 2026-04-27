package com.hrm.erp.modules.shift.repository;

import com.hrm.erp.modules.shift.domain.Shift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, UUID> {
    
    Optional<Shift> findByCode(String code);
    
    boolean existsByCode(String code);
}
package com.hrm.erp.modules.employmenthistory.repository;

import com.hrm.erp.modules.employmenthistory.domain.EmploymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HistoryRepository extends JpaRepository<EmploymentHistory, UUID> {
    List<EmploymentHistory> findByEmployeeIdOrderByChangedAtDesc(UUID employeeId);
}
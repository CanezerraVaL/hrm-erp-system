package com.hrm.erp.modules.payroll.repository;

import com.hrm.erp.modules.payroll.domain.PayrollJobLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PayrollJobLogRepository extends JpaRepository<PayrollJobLog, UUID> {
}

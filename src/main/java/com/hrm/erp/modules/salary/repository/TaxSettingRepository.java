package com.hrm.erp.modules.salary.repository;

import com.hrm.erp.modules.salary.domain.TaxSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;
import java.util.List;

@Repository
public interface TaxSettingRepository extends JpaRepository<TaxSetting, UUID> {
    List<TaxSetting> findAllByIsActiveTrue();
}
package com.hrm.erp.modules.employmenthistory.service;

import java.util.UUID;

public interface EmploymentHistoryService {
    void logChange(UUID employeeId, String field, String oldValue, String newValue, UUID changedBy, String type);
}
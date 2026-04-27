package com.hrm.erp.modules.employmenthistory.service;

import com.hrm.erp.modules.employee.domain.Employee;
import com.hrm.erp.modules.employee.repository.EmployeeRepository;
import com.hrm.erp.modules.employmenthistory.domain.EmploymentHistory;
import com.hrm.erp.modules.employmenthistory.repository.HistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class EmploymentHistoryServiceImpl implements EmploymentHistoryService {

    private final HistoryRepository historyRepository;
    private final EmployeeRepository employeeRepository;

    public EmploymentHistoryServiceImpl(HistoryRepository historyRepository,
                                        EmployeeRepository employeeRepository) {
        this.historyRepository = historyRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public void logChange(UUID employeeId, String field, String oldValue, String newValue, UUID changedBy, String type) {
        if (oldValue == null && newValue == null) return;
        if (oldValue != null && oldValue.equals(newValue)) return;

        // ✅ FIX: Fetch Employee Entity first
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));

        EmploymentHistory history = EmploymentHistory.builder()
            .employee(employee) // ✅ Use Entity, not ID
            .fieldChanged(field)
            .oldValue(oldValue)
            .newValue(newValue)
            .changedBy(changedBy)
            .changeType(type)
            .build();
        
        historyRepository.save(history);
    }
}
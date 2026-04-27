package com.hrm.erp.modules.employee.service;

import com.hrm.erp.modules.employee.dto.CreateEmployeeRequest;
import com.hrm.erp.modules.employee.dto.EmployeeDTO;
import com.hrm.erp.modules.employee.dto.UpdateEmployeeRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface EmployeeService {
    EmployeeDTO createEmployee(CreateEmployeeRequest request);
    EmployeeDTO getEmployeeById(UUID id);
    Page<EmployeeDTO> getAllEmployees(Pageable pageable);
    
    // ✅ ADDED: Update Employee Method
    EmployeeDTO updateEmployee(UUID id, UpdateEmployeeRequest request, UUID currentUserId);
    
    void deactivateEmployee(UUID id);
    void activateEmployee(UUID id);
    void deleteEmployee(UUID id);
}
package com.hrm.erp.modules.employee.service;

import com.hrm.erp.common.exception.BusinessException;
import com.hrm.erp.common.exception.ResourceNotFoundException;
import com.hrm.erp.modules.audit.annotation.AuditLog;
import com.hrm.erp.modules.employee.domain.Department;
import com.hrm.erp.modules.employee.domain.Designation;
import com.hrm.erp.modules.employee.domain.Employee;
import com.hrm.erp.modules.employee.domain.Role;
import com.hrm.erp.modules.employee.dto.CreateEmployeeRequest;
import com.hrm.erp.modules.employee.dto.EmployeeDTO;
import com.hrm.erp.modules.employee.dto.UpdateEmployeeRequest;
import com.hrm.erp.modules.employee.repository.EmployeeRepository;
import com.hrm.erp.modules.department.repository.DepartmentRepository;
import com.hrm.erp.modules.designation.repository.DesignationRepository;
import com.hrm.erp.modules.role.repository.RoleRepository;
import com.hrm.erp.modules.employmenthistory.service.EmploymentHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final DepartmentRepository departmentRepository;
    private final DesignationRepository designationRepository;
    private final IdGeneratorService idGeneratorService;
    // ✅ ADDED: History Service
    private final EmploymentHistoryService employmentHistoryService;

    @Override
    @Transactional
    @AuditLog(action = "CREATE", entityType = "EMPLOYEE", logResponse = true)
    public EmployeeDTO createEmployee(CreateEmployeeRequest request) {
        log.info("Creating employee with email: {}", request.email());

        if (employeeRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email already exists: " + request.email());
        }

        String employeeCode = idGeneratorService.generateEmployeeCode();

        if (employeeRepository.existsByEmployeeCode(employeeCode)) {
            throw new BusinessException("Generated employee code already exists. Please try again.");
        }

        Role role = roleRepository.findById(request.roleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role", request.roleId()));

        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", request.departmentId()));

        Designation designation = designationRepository.findById(request.designationId())
                .orElseThrow(() -> new ResourceNotFoundException("Designation", request.designationId()));

        Employee employee = Employee.builder()
                .employeeCode(employeeCode)
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .phone(request.phone())
                .role(role)
                .department(department)
                .designation(designation)
                .status("ACTIVE")
                .isDeleted(false)
                .build();

        Employee saved = employeeRepository.save(employee);
        log.info("Employee created with ID: {} and Code: {}", saved.getId(), saved.getEmployeeCode());
        
        return mapToDTO(saved);
    }

    @Override
    public EmployeeDTO getEmployeeById(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        return mapToDTO(employee);
    }

    @Override
    public Page<EmployeeDTO> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable).map(this::mapToDTO);
    }

    @Override
    @Transactional
    @AuditLog(action = "UPDATE", entityType = "EMPLOYEE", logResponse = true)
    public EmployeeDTO updateEmployee(UUID id, UpdateEmployeeRequest request, UUID currentUserId) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        // ✅ Log Department Change
        if (request.departmentId() != null && !employee.getDepartment().getId().equals(request.departmentId())) {
            String oldDept = employee.getDepartment().getName();
            Department newDept = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", request.departmentId()));
            
            employee.setDepartment(newDept);
            
            employmentHistoryService.logChange(
                id, "department", oldDept, newDept.getName(), currentUserId, "TRANSFER"
            );
        }

        // ✅ Log Designation Change
        if (request.designationId() != null && !employee.getDesignation().getId().equals(request.designationId())) {
            String oldDesig = employee.getDesignation().getTitle();
            Designation newDesig = designationRepository.findById(request.designationId())
                .orElseThrow(() -> new ResourceNotFoundException("Designation", request.designationId()));
            
            employee.setDesignation(newDesig);
            
            employmentHistoryService.logChange(
                id, "designation", oldDesig, newDesig.getTitle(), currentUserId, "PROMOTION"
            );
        }

        // ✅ Log Role Change
        if (request.roleId() != null && !employee.getRole().getId().equals(request.roleId())) {
            String oldRole = employee.getRole().getName();
            Role newRole = roleRepository.findById(request.roleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role", request.roleId()));
            
            employee.setRole(newRole);
            
            employmentHistoryService.logChange(
                id, "role", oldRole, newRole.getName(), currentUserId, "ROLE_CHANGE"
            );
        }

        // Update other fields
        if (request.firstName() != null) employee.setFirstName(request.firstName());
        if (request.lastName() != null) employee.setLastName(request.lastName());
        if (request.phone() != null) employee.setPhone(request.phone());

        Employee updated = employeeRepository.save(employee);
        log.info("Employee {} updated by user {}", id, currentUserId);
        
        return mapToDTO(updated);
    }

    @Override
    @Transactional
    @AuditLog(action = "UPDATE", entityType = "EMPLOYEE", logResponse = true)
    public void deactivateEmployee(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        
        employee.suspend();
        employeeRepository.save(employee);
        log.info("Employee {} suspended", id);
    }

    @Override
    @Transactional
    @AuditLog(action = "DELETE", entityType = "EMPLOYEE", logResponse = false)
    public void deleteEmployee(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        
        employee.softDelete();
        employeeRepository.save(employee);
        log.info("Employee {} marked as deleted", id);
    }

    @Override
    @Transactional
    @AuditLog(action = "ACTIVATE", entityType = "EMPLOYEE", logResponse = true)
    public void activateEmployee(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        
        employee.activate();
        employeeRepository.save(employee);
        log.info("Employee {} activated", id);
    }

    private EmployeeDTO mapToDTO(Employee e) {
        return new EmployeeDTO(
                e.getId(),
                e.getEmployeeCode(),
                e.getEmail(),
                e.getFirstName(),
                e.getLastName(),
                e.getPhone(),
                e.getDepartment() != null ? e.getDepartment().getName() : "Unknown",
                e.getDesignation() != null ? e.getDesignation().getTitle() : "Unknown",
                e.getRole() != null ? e.getRole().getName() : "Unknown",
                e.getStatus(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
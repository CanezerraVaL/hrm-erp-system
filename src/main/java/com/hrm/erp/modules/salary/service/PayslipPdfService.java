package com.hrm.erp.modules.salary.service;

import com.hrm.erp.modules.salary.domain.PayrollSlip;
import com.hrm.erp.modules.employee.domain.Employee;
import com.hrm.erp.modules.employee.repository.EmployeeRepository;
import com.hrm.erp.common.utils.PdfGeneratorUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class PayslipPdfService {

    private final EmployeeRepository employeeRepository;

    public byte[] generatePayslipPdf(PayrollSlip slip) throws IOException {
        
        // Fetch employee data
        String employeeName = "N/A";
        String employeeCode = "N/A";
        
        Optional<Employee> employeeOpt = employeeRepository.findById(slip.getEmployeeId());
        if (employeeOpt.isPresent()) {
            Employee emp = employeeOpt.get();
            employeeName = emp.getFullName();
            employeeCode = emp.getEmployeeCode() != null ? emp.getEmployeeCode() : "N/A";
        }

        // Generate PDF using utility
        return PdfGeneratorUtil.generatePayslipPdf(
            employeeName,
            employeeCode,
            slip.getMonth() + "/" + slip.getYear(),
            slip.getStatus() != null ? slip.getStatus() : "DRAFT",
            slip.getGrossSalary(),
            slip.getTotalDeductions(),
            slip.getNetSalary()
        );
    }
}
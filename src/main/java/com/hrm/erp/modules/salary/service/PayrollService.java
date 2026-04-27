package com.hrm.erp.modules.salary.service;

import com.hrm.erp.common.exception.ResourceNotFoundException;
import com.hrm.erp.modules.leave.repository.LeaveRequestRepository;
import com.hrm.erp.modules.salary.domain.PayrollSlip;
import com.hrm.erp.modules.salary.domain.SalaryStructure;
import com.hrm.erp.modules.salary.repository.PayrollSlipRepository;
import com.hrm.erp.modules.salary.repository.SalaryStructureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PayrollService {

    private final PayrollSlipRepository payrollSlipRepository;
    private final SalaryStructureRepository salaryStructureRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    @Transactional
    public List<PayrollSlip> generateMonthlyPayroll(int month, int year) {
        log.info("Generating monthly payroll for {}/{}", month, year);
        List<SalaryStructure> activeStructures = salaryStructureRepository.findAllByIsActiveTrue();
        List<PayrollSlip> generatedSlips = new ArrayList<>();

        for (SalaryStructure structure : activeStructures) {
            try {
                if (!payrollSlipRepository.existsByEmployeeIdAndMonthAndYear(structure.getEmployeeId(), month, year)) {
                    PayrollSlip slip = calculateAndSavePayroll(structure, month, year);
                    generatedSlips.add(slip);
                }
            } catch (Exception e) {
                log.error("Failed to generate payroll for employee {}: {}", structure.getEmployeeId(), e.getMessage());
            }
        }

        return generatedSlips;
    }

    @Transactional
    public PayrollSlip generatePayrollForEmployee(UUID employeeId, int month, int year) {
        if (payrollSlipRepository.existsByEmployeeIdAndMonthAndYear(employeeId, month, year)) {
            throw new RuntimeException("Payroll already exists for this month and year");
        }

        SalaryStructure structure = salaryStructureRepository.findTopByEmployeeIdAndIsActiveTrueOrderByEffectiveFromDesc(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Active salary structure not found for employee"));

        return calculateAndSavePayroll(structure, month, year);
    }

    public List<PayrollSlip> getEmployeeSlips(UUID employeeId) {
        return payrollSlipRepository.findByEmployeeIdOrderByYearDescMonthDesc(employeeId);
    }

    public PayrollSlip getPayrollSlipById(UUID id) {
        return payrollSlipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll slip not found"));
    }

    private PayrollSlip calculateAndSavePayroll(SalaryStructure structure, int month, int year) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        int unpaidLeaves = leaveRequestRepository.countUnpaidLeaves(structure.getEmployeeId(), start, end);
        int daysInMonth = yearMonth.lengthOfMonth();

        BigDecimal basicPay = structure.getBasicPay();
        BigDecimal dailyRate = basicPay.divide(BigDecimal.valueOf(daysInMonth), 4, RoundingMode.HALF_UP);
        BigDecimal leaveDeduction = dailyRate.multiply(BigDecimal.valueOf(unpaidLeaves));

        BigDecimal grossSalary = structure.getTotalGross();
        BigDecimal netSalary = grossSalary.subtract(leaveDeduction);

        PayrollSlip slip = PayrollSlip.builder()
                .employeeId(structure.getEmployeeId())
                .month(month)
                .year(year)
                .grossSalary(grossSalary)
                .totalDeductions(leaveDeduction)
                .netSalary(netSalary)
                .status("GENERATED")
                .generatedAt(java.time.ZonedDateTime.now())
                .build();

        return payrollSlipRepository.save(slip);
    }
}

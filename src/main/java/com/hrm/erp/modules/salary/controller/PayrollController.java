package com.hrm.erp.modules.salary.controller;

import com.hrm.erp.modules.salary.domain.PayrollSlip;
import com.hrm.erp.modules.salary.service.PayrollService;
import com.hrm.erp.modules.salary.service.PayslipPdfService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
@Slf4j
public class PayrollController {

    private final PayrollService payrollService;
    private final PayslipPdfService pdfService;

    @PostMapping("/generate")
    public ResponseEntity<List<PayrollSlip>> generateMonthlyPayroll(
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(payrollService.generateMonthlyPayroll(month, year));
    }

    @PostMapping("/generate/{employeeId}")
    public ResponseEntity<PayrollSlip> generateEmployeePayroll(
            @PathVariable UUID employeeId,
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(payrollService.generatePayrollForEmployee(employeeId, month, year));
    }

    @GetMapping("/slips/{employeeId}")
    public ResponseEntity<List<PayrollSlip>> getEmployeeSlips(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(payrollService.getEmployeeSlips(employeeId));
    }

    // ✅ FIXED: PDF Download Endpoint
    @GetMapping("/slips/{id}/pdf")
    public ResponseEntity<byte[]> downloadPayslip(@PathVariable UUID id) {
        try {
            PayrollSlip slip = payrollService.getPayrollSlipById(id);
            
            if (slip == null) {
                return ResponseEntity.notFound().build();
            }

            byte[] pdfContent = pdfService.generatePayslipPdf(slip);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "payslip-" + id.toString().substring(0, 8) + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(pdfContent.length)
                    .body(pdfContent);

        } catch (Exception e) {
            log.error("Error generating PDF for slip ID: {}", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
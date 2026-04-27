package com.hrm.erp.modules.salary.controller;

import com.hrm.erp.modules.payroll.service.BankExportService;
import com.hrm.erp.modules.salary.dto.BankExportDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll/export")
@RequiredArgsConstructor
@Slf4j
public class BankExportController {

    private final BankExportService bankExportService;

    /**
     * Get bank export data as JSON
     * GET /api/payroll/export/data?month=3&year=2026
     */
    @GetMapping("/data")
    public ResponseEntity<List<BankExportDto>> getExportData(
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return ResponseEntity.ok(bankExportService.getBankExportData(month, year));
    }

    /**
     * Download Excel file
     * GET /api/payroll/export/excel?month=3&year=2026
     */
    @GetMapping("/excel")
    public ResponseEntity<byte[]> downloadExcel(
            @RequestParam Integer month,
            @RequestParam Integer year) {
        try {
            byte[] excelContent = bankExportService.generateExcelExport(month, year);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "bank-transfer-" + month + "-" + year + ".xlsx");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(excelContent.length)
                    .body(excelContent);

        } catch (Exception e) {
            log.error("Error generating Excel export", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Download CSV file
     * GET /api/payroll/export/csv?month=3&year=2026
     */
    @GetMapping("/csv")
    public ResponseEntity<byte[]> downloadCsv(
            @RequestParam Integer month,
            @RequestParam Integer year) {
        try {
            byte[] csvContent = bankExportService.generateCsvExport(month, year);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDispositionFormData("attachment", "bank-transfer-" + month + "-" + year + ".csv");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(csvContent.length)
                    .body(csvContent);

        } catch (Exception e) {
            log.error("Error generating CSV export", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
package com.hrm.erp.modules.payroll.service;

import com.hrm.erp.modules.employee.domain.Employee;
import com.hrm.erp.modules.employee.repository.EmployeeRepository;
import com.hrm.erp.modules.salary.domain.PayrollSlip;
import com.hrm.erp.modules.salary.dto.BankExportDto;
import com.hrm.erp.modules.salary.repository.PayrollSlipRepository;
import com.hrm.erp.modules.payroll.domain.BankExportLog;
import com.hrm.erp.modules.payroll.repository.BankExportLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class BankExportService {

    private final PayrollSlipRepository payrollSlipRepository;
    private final EmployeeRepository employeeRepository;
    private final BankExportLogRepository bankExportLogRepository;

    public List<BankExportDto> getBankExportData(Integer month, Integer year) {
        List<PayrollSlip> slips = payrollSlipRepository.findByMonthAndYear(month, year);

        return slips.stream()
                .map(slip -> {
                    Employee emp = employeeRepository.findById(slip.getEmployeeId()).orElse(null);
                    
                    // ✅ FIXED: Use correct Employee methods
                    String employeeName = emp != null ? emp.getFullName() : "Unknown";
                    String employeeCode = emp != null ? emp.getEmployeeCode() : "N/A";
                    String bankName = (emp != null && emp.getBankName() != null) ? emp.getBankName() : "N/A";
                    String accountNumber = (emp != null && emp.getAccountNumber() != null) ? emp.getAccountNumber() : "N/A";
                    String ifscCode = (emp != null && emp.getIfscCode() != null) ? emp.getIfscCode() : "N/A";
                    BigDecimal netSalary = slip.getNetSalary() != null ? slip.getNetSalary() : BigDecimal.ZERO;
                    
                    return BankExportDto.builder()
                            .employeeId(slip.getEmployeeId())
                            .employeeName(employeeName)
                            .employeeCode(employeeCode)
                            .bankName(bankName)
                            .accountNumber(accountNumber)
                            .ifscCode(ifscCode)
                            .netSalary(netSalary)
                            .month(slip.getMonth())
                            .year(slip.getYear())
                            .build();
                })
                .collect(Collectors.toList());
    }

    public byte[] generateExcelExport(Integer month, Integer year) throws IOException {
        log.info("Generating Excel bank export for {}-{}", month, year);
        List<BankExportDto> data = getBankExportData(month, year);

        byte[] content;
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Bank Transfer");
            // ... (rest of the Excel generation logic remains same)
            Row headerRow = sheet.createRow(0);
            String[] headers = {"Employee Code", "Employee Name", "Bank Name", "Account Number", "IFSC Code", "Net Salary"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(createHeaderStyle(workbook));
            }

            int rowNum = 1;
            for (BankExportDto dto : data) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(dto.getEmployeeCode());
                row.createCell(1).setCellValue(dto.getEmployeeName());
                row.createCell(2).setCellValue(dto.getBankName());
                row.createCell(3).setCellValue(dto.getAccountNumber());
                row.createCell(4).setCellValue(dto.getIfscCode());
                row.createCell(5).setCellValue(dto.getNetSalary().doubleValue());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            content = outputStream.toByteArray();
        }

        // Log the export
        bankExportLogRepository.save(BankExportLog.builder()
                .month(month)
                .year(year)
                .exportFormat("Excel")
                .build());

        return content;
    }

    public byte[] generateCsvExport(Integer month, Integer year) throws IOException {
        log.info("Generating CSV bank export for {}-{}", month, year);
        List<BankExportDto> data = getBankExportData(month, year);

        StringBuilder csv = new StringBuilder();
        csv.append("Employee Code,Employee Name,Bank Name,Account Number,IFSC Code,Net Salary\n");

        for (BankExportDto dto : data) {
            csv.append(dto.getEmployeeCode()).append(",")
               .append(dto.getEmployeeName()).append(",")
               .append(dto.getBankName()).append(",")
               .append(dto.getAccountNumber()).append(",")
               .append(dto.getIfscCode()).append(",")
               .append(dto.getNetSalary()).append("\n");
        }

        byte[] content = csv.toString().getBytes();

        // Log the export
        bankExportLogRepository.save(BankExportLog.builder()
                .month(month)
                .year(year)
                .exportFormat("CSV")
                .build());

        return content;
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}
package com.hrm.erp.modules.salary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankExportDto {
    private UUID employeeId;
    private String employeeName;
    private String employeeCode;
    private String bankName;
    private String accountNumber;
    private String ifscCode;
    private BigDecimal netSalary;
    private Integer month;
    private Integer year;
}
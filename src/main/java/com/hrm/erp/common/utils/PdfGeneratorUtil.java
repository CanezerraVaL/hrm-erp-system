package com.hrm.erp.common.utils;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.common.PDRectangle;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * PDF Generator Utility using Apache PDFBox 2.x
 * Uses standard java.awt.Color - no external color library conflicts.
 */
public class PdfGeneratorUtil {

    // ✅ Standard Java AWT Colors - RGB (0-255)
    public static final Color HEADER_COLOR = new Color(41, 128, 185);
    public static final Color TEXT_COLOR = new Color(44, 62, 80);
    public static final Color BORDER_COLOR = new Color(200, 200, 200);
    public static final Color WHITE = Color.WHITE;

    /**
     * Generates a payslip PDF using Apache PDFBox.
     */
    public static byte[] generatePayslipPdf(
            String employeeName,
            String employeeCode,
            String payPeriod,
            String status,
            BigDecimal grossSalary,
            BigDecimal totalDeductions,
            BigDecimal netSalary
    ) throws IOException {
        
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                
                // Add header
                addHeader(stream, "HRM ERP System", "Payroll Department");
                
                // Add employee info
                addEmployeeInfo(stream, employeeName, employeeCode, payPeriod, status);
                
                // Add salary table
                addSalaryTable(stream, grossSalary, totalDeductions, netSalary);
                
                // Add footer
                addFooter(stream);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }

    private static void addHeader(PDPageContentStream stream, String company, String department) 
            throws IOException {
        
        stream.beginText();
        stream.setFont(PDType1Font.HELVETICA, 10);
        stream.setNonStrokingColor(TEXT_COLOR);
        stream.newLineAtOffset(400, 780);
        stream.showText(company);
        stream.newLineAtOffset(0, -12);
        stream.showText(department);
        stream.newLineAtOffset(0, -12);
        stream.showText("Generated on: " + LocalDate.now());
        stream.endText();
    }

    private static void addEmployeeInfo(PDPageContentStream stream, 
            String name, String code, String period, String status) throws IOException {
        
        float startY = 730;
        float labelX = 50;
        float valueX = 200;
        
        stream.setFont(PDType1Font.HELVETICA_BOLD, 10);
        stream.setNonStrokingColor(TEXT_COLOR);
        
        // Labels
        stream.beginText();
        stream.newLineAtOffset(labelX, startY);
        stream.showText("Employee Name:");
        stream.newLineAtOffset(0, -15);
        stream.showText("Employee Code:");
        stream.newLineAtOffset(0, -15);
        stream.showText("Pay Period:");
        stream.newLineAtOffset(0, -15);
        stream.showText("Status:");
        stream.endText();
        
        // Values
        stream.setFont(PDType1Font.HELVETICA, 10);
        stream.beginText();
        stream.newLineAtOffset(valueX, startY);
        stream.showText(name != null ? name : "N/A");
        stream.newLineAtOffset(0, -15);
        stream.showText(code != null ? code : "N/A");
        stream.newLineAtOffset(0, -15);
        stream.showText(period);
        stream.newLineAtOffset(0, -15);
        stream.showText(status != null ? status : "DRAFT");
        stream.endText();
    }

    private static void addSalaryTable(PDPageContentStream stream,
            BigDecimal gross, BigDecimal deductions, BigDecimal net) throws IOException {
        
        float tableY = 580;
        float col1X = 50, col2X = 300, col3X = 420;
        
        // Header Row - Blue background
        drawColoredRect(stream, col1X, tableY + 5, 450, 20, HEADER_COLOR);
        
        stream.setFont(PDType1Font.HELVETICA_BOLD, 11);
        stream.setNonStrokingColor(WHITE);
        stream.beginText();
        stream.newLineAtOffset(col1X + 5, tableY + 10);
        stream.showText("Description");
        stream.newLineAtOffset(col2X - col1X, 0);
        stream.showText("Earnings");
        stream.newLineAtOffset(col3X - col2X, 0);
        stream.showText("Deductions");
        stream.endText();
        
        // Data Rows
        stream.setFont(PDType1Font.HELVETICA, 10);
        stream.setNonStrokingColor(TEXT_COLOR);
        float dataY = tableY - 20;
        
        // Gross Salary
        stream.beginText();
        stream.newLineAtOffset(col1X, dataY);
        stream.showText("Gross Salary");
        stream.newLineAtOffset(col2X - col1X, 0);
        stream.showText(formatCurrency(gross));
        stream.newLineAtOffset(col3X - col2X, 0);
        stream.showText("-");
        stream.endText();
        
        // Total Deductions
        stream.beginText();
        stream.newLineAtOffset(col1X, dataY - 15);
        stream.showText("Total Deductions");
        stream.newLineAtOffset(col2X - col1X, 0);
        stream.showText("-");
        stream.newLineAtOffset(col3X - col2X, 0);
        stream.showText(formatCurrency(deductions));
        stream.endText();
        
        // Net Salary (Highlighted)
        stream.setFont(PDType1Font.HELVETICA_BOLD, 12);
        stream.setNonStrokingColor(HEADER_COLOR);
        stream.beginText();
        stream.newLineAtOffset(col1X, dataY - 35);
        stream.showText("Net Salary");
        stream.newLineAtOffset(col2X - col1X + 100, 0);
        stream.showText(formatCurrency(net));
        stream.endText();
    }

    private static void addFooter(PDPageContentStream stream) throws IOException {
        stream.setFont(PDType1Font.HELVETICA, 10);
        stream.setNonStrokingColor(TEXT_COLOR);
        stream.beginText();
        stream.newLineAtOffset(350, 50);
        stream.showText("__________________________");
        stream.newLineAtOffset(0, -12);
        stream.showText("Authorized Signature");
        stream.endText();
    }

    // ✅ Helper: Draw colored rectangle for table headers
    private static void drawColoredRect(PDPageContentStream stream, 
            float x, float y, float width, float height, Color color) throws IOException {
        
        stream.setNonStrokingColor(color);
        stream.addRect(x, y, width, height);
        stream.fill();
    }

    // ✅ Helper: Format currency
    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) return "0.00";
        return String.format("%.2f", amount);
    }
}
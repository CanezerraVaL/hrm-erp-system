package com.hrm.erp.modules.employmenthistory.controller;

import com.hrm.erp.modules.employmenthistory.domain.EmploymentHistory;
import com.hrm.erp.modules.employmenthistory.repository.HistoryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/employment-history")
@RequiredArgsConstructor
@Tag(name = "Employment History", description = "View employee job change history")
public class EmploymentHistoryController {

    private final HistoryRepository historyRepository;

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Get Employment History for Employee")
    public ResponseEntity<List<EmploymentHistory>> getEmployeeHistory(@PathVariable UUID employeeId) {
        List<EmploymentHistory> history = historyRepository.findByEmployeeIdOrderByChangedAtDesc(employeeId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{historyId}")
    @Operation(summary = "Get Specific History Record")
    public ResponseEntity<EmploymentHistory> getHistoryRecord(@PathVariable UUID historyId) {
        EmploymentHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("History record not found"));
        return ResponseEntity.ok(history);
    }

    @GetMapping("/all")
    @Operation(summary = "Get All History Records (Admin Only)")
    public ResponseEntity<List<EmploymentHistory>> getAllHistory() {
        List<EmploymentHistory> history = historyRepository.findAll();
        return ResponseEntity.ok(history);
    }
}
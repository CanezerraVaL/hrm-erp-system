package com.hrm.erp.modules.salary.controller;

import com.hrm.erp.modules.salary.domain.SalaryStructure;
import com.hrm.erp.modules.salary.repository.SalaryStructureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/salary/structure")
@RequiredArgsConstructor
public class SalaryStructureController {

    private final SalaryStructureRepository repository;

    @PostMapping
    public ResponseEntity<SalaryStructure> createStructure(@RequestBody SalaryStructure structure) {
        // Basic validation could be added here
        return ResponseEntity.ok(repository.save(structure));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<SalaryStructure>> getEmployeeStructures(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(repository.findAllByEmployeeId(employeeId));
    }
    
    // Add this method to SalaryStructureRepository if not exists:
    // List<SalaryStructure> findAllByEmployeeId(UUID employeeId);
}
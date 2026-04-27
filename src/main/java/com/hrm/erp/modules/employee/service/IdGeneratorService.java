package com.hrm.erp.modules.employee.service;

import com.hrm.erp.common.exception.BusinessException;
import com.hrm.erp.modules.employee.domain.DbSequence;
import com.hrm.erp.modules.employee.repository.EmployeeSequenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Year;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdGeneratorService {

    private final EmployeeSequenceRepository sequenceRepository;

    /**
     * Generates unique employee code in format: EMP{YYYY}{SEQ}
     * Example: EMP2024000001
     */
    @Transactional
    public String generateEmployeeCode() {
        String seqName = "employee_code_seq";
        int year = Year.now().getValue();
        
        DbSequence sequence = sequenceRepository.findBySeqName(seqName)
            .orElseThrow(() -> new BusinessException("Sequence not found: " + seqName));

        // ✅ Increment sequence (lock held during transaction)
        sequence.setCurrentValue(sequence.getCurrentValue() + 1);
        sequenceRepository.save(sequence);

        // ✅ Format: EMP2024000001 (6-digit padded sequence)
        String employeeCode = String.format("EMP%d%06d", year, sequence.getCurrentValue());
        
        log.info("Generated employee code: {}", employeeCode);
        return employeeCode;
    }
}
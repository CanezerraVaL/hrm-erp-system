package com.hrm.erp.modules.payroll.job;

import com.hrm.erp.modules.payroll.domain.PayrollJobLog;
import com.hrm.erp.modules.payroll.repository.PayrollJobLogRepository;
import com.hrm.erp.modules.salary.domain.PayrollSlip;
import com.hrm.erp.modules.salary.service.PayrollService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class MonthlyPayrollJob extends QuartzJobBean {

    private final PayrollService payrollService;
    private final PayrollJobLogRepository payrollJobLogRepository;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        log.info("🚀 Starting Automated Monthly Payroll Job...");
        
        ZonedDateTime startTime = ZonedDateTime.now();
        PayrollJobLog jobLog = PayrollJobLog.builder()
                .jobName("MONTHLY_PAYROLL_JOB")
                .executionDate(startTime)
                .status("PENDING")
                .build();
        jobLog = payrollJobLogRepository.save(jobLog);
        
        try {
            int month = LocalDateTime.now().getMonthValue();
            int year = LocalDateTime.now().getYear();

            List<PayrollSlip> processedSlips = payrollService.generateMonthlyPayroll(month, year);

            log.info("✅ Payroll Job Completed. Records Processed: {}", processedSlips.size());
            
            jobLog.setStatus("SUCCESS");
            jobLog.setRecordsProcessed(processedSlips.size());
            payrollJobLogRepository.save(jobLog);
            
        } catch (Exception e) {
            log.error("❌ Payroll Job Failed", e);
            jobLog.setStatus("FAILED");
            jobLog.setErrorMessage(e.getMessage());
            payrollJobLogRepository.save(jobLog);
            throw new JobExecutionException(e);
        }
    }
}
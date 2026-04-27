package com.hrm.erp.modules.payroll.config;

import com.hrm.erp.modules.payroll.job.MonthlyPayrollJob;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PayrollSchedulerConfig {

    @Bean
    public JobDetail payrollJobDetail() {
        return JobBuilder.newJob(MonthlyPayrollJob.class)
                .withIdentity("monthlyPayrollJob")
                .withDescription("Generates payroll slips on the 1st of every month")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger payrollTrigger() {
        // Cron: 0 0 2 1 * ? -> Runs at 2 AM on the 1st day of every month
        CronScheduleBuilder scheduleBuilder = CronScheduleBuilder.cronSchedule("0 0 2 1 * ?");
        
        return TriggerBuilder.newTrigger()
                .forJob(payrollJobDetail())
                .withIdentity("monthlyPayrollTrigger")
                .withSchedule(scheduleBuilder)
                .build();
    }
}
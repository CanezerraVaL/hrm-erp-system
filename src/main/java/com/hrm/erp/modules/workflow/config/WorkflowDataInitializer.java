package com.hrm.erp.modules.workflow.config;

import com.hrm.erp.modules.workflow.domain.WorkflowDefinition;
import com.hrm.erp.modules.workflow.domain.WorkflowStep;
import com.hrm.erp.modules.workflow.enums.WorkflowType;
import com.hrm.erp.modules.workflow.repository.WorkflowDefinitionRepository;
import com.hrm.erp.modules.workflow.repository.WorkflowStepRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class WorkflowDataInitializer implements CommandLineRunner {

    private final WorkflowDefinitionRepository definitionRepository;
    private final WorkflowStepRepository stepRepository;

    @Override
    public void run(String... args) {
        // Check if workflow definitions already exist
        if (definitionRepository.count() > 0) {
            return;
        }

        // Create Leave Approval Workflow
        WorkflowDefinition leaveWorkflow = WorkflowDefinition.builder()
            .name("Leave Request Approval")
            .workflowType(WorkflowType.LEAVE)
            .description("Multi-level approval for leave requests")
            .isActive(true)
            .build();

        leaveWorkflow = definitionRepository.save(leaveWorkflow);

        // Step 1: Manager Approval
        WorkflowStep step1 = WorkflowStep.builder()
            .workflowDefinition(leaveWorkflow)
            .stepOrder(1)
            .approverRole("MANAGER")
            .isRequired(true)
            .build();

        // Step 2: HR Approval
        WorkflowStep step2 = WorkflowStep.builder()
            .workflowDefinition(leaveWorkflow)
            .stepOrder(2)
            .approverRole("HR")
            .isRequired(true)
            .build();

        stepRepository.saveAll(List.of(step1, step2));

        // Create Payroll Approval Workflow
        WorkflowDefinition payrollWorkflow = WorkflowDefinition.builder()
            .name("Payroll Approval")
            .workflowType(WorkflowType.PAYROLL)
            .description("HR approval for payroll generation")
            .isActive(true)
            .build();

        payrollWorkflow = definitionRepository.save(payrollWorkflow);

        // Step 1: HR Approval for Payroll
        WorkflowStep payrollStep = WorkflowStep.builder()
            .workflowDefinition(payrollWorkflow)
            .stepOrder(1)
            .approverRole("HR")
            .isRequired(true)
            .build();

        stepRepository.save(payrollStep);

        System.out.println("✅ Workflow definitions initialized successfully");
    }
}
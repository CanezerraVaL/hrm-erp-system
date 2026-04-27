package com.hrm.erp.modules.workflow.repository;

import com.hrm.erp.modules.workflow.domain.WorkflowStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WorkflowStepRepository extends JpaRepository<WorkflowStep, UUID> {
    List<WorkflowStep> findByWorkflowDefinitionIdOrderByStepOrderAsc(UUID workflowDefinitionId);
    void deleteByWorkflowDefinitionId(UUID workflowDefinitionId);
}
package com.hrm.erp.modules.workflow.repository;

import com.hrm.erp.modules.workflow.domain.WorkflowDefinition;
import com.hrm.erp.modules.workflow.enums.WorkflowType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkflowDefinitionRepository extends JpaRepository<WorkflowDefinition, UUID> {
    Optional<WorkflowDefinition> findByWorkflowTypeAndIsActiveTrue(WorkflowType workflowType);
    List<WorkflowDefinition> findByIsActiveTrue();
    List<WorkflowDefinition> findByWorkflowType(WorkflowType workflowType);
}
package com.hrm.erp.modules.workflow.repository;

import com.hrm.erp.modules.workflow.domain.WorkflowInstance;
import com.hrm.erp.modules.workflow.enums.WorkflowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, UUID> {
    List<WorkflowInstance> findByStatus(WorkflowStatus status);
    List<WorkflowInstance> findByEntityTypeAndEntityId(String entityType, UUID entityId);
    Optional<WorkflowInstance> findByEntityTypeAndEntityIdAndStatus(String entityType, UUID entityId, WorkflowStatus status);
    List<WorkflowInstance> findByInitiatedBy(UUID userId);
}
package com.hrm.erp.modules.workflow.repository;

import com.hrm.erp.modules.workflow.domain.ApprovalHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, UUID> {
    List<ApprovalHistory> findByWorkflowInstanceId(UUID workflowInstanceId);
    List<ApprovalHistory> findByApproverId(UUID approverId);
}
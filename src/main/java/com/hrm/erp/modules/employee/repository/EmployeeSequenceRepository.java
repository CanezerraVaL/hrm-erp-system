package com.hrm.erp.modules.employee.repository;

import com.hrm.erp.modules.employee.domain.DbSequence;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import java.util.Optional;

@Repository
public interface EmployeeSequenceRepository extends JpaRepository<DbSequence, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE) // ✅ Critical for thread safety
    @Query("SELECT s FROM DbSequence s WHERE s.seqName = :seqName")
    Optional<DbSequence> findBySeqName(@Param("seqName") String seqName);
}
package com.lms.repository;

import com.lms.entity.KFSEntity;
import com.lms.entity.KFSTriggerEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KFSRepository extends JpaRepository<KFSEntity, Long> {
    
    /**
     * Find all KFS documents for a loan ordered by version number descending
     */
    List<KFSEntity> findByLoanIdOrderByVersionNumberDesc(String loanId);
    
    /**
     * Find the latest KFS document for a loan
     */
    Optional<KFSEntity> findFirstByLoanIdOrderByVersionNumberDesc(String loanId);
    
    /**
     * Find KFS document by loan ID and version number
     */
    Optional<KFSEntity> findByLoanIdAndVersionNumber(String loanId, Integer versionNumber);
    
    /**
     * Get the maximum version number for a loan
     */
    @Query("SELECT COALESCE(MAX(k.versionNumber), 0) FROM KFSEntity k WHERE k.loanId = :loanId")
    Integer getMaxVersionNumber(@Param("loanId") String loanId);
    
    /**
     * Find KFS documents by trigger event
     */
    List<KFSEntity> findByTriggerEvent(KFSTriggerEvent triggerEvent);
    
    /**
     * Count total KFS documents for a loan
     */
    long countByLoanId(String loanId);
}

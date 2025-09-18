package com.lms.repository;

import com.lms.entity.LoanEventHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanEventHistoryRepository extends JpaRepository<LoanEventHistoryEntity, Long> {
    
    @Query("SELECT leh FROM LoanEventHistoryEntity leh WHERE leh.loan.loanId = :loanId ORDER BY leh.changeDate DESC")
    List<LoanEventHistoryEntity> findByLoanLoanIdOrderByEventTimestampDesc(@Param("loanId") String loanId);
    
    @Query("SELECT leh FROM LoanEventHistoryEntity leh WHERE leh.loan.loanId = :loanId AND leh.eventType = :eventType ORDER BY leh.changeDate DESC")
    List<LoanEventHistoryEntity> findByLoanLoanIdAndEventTypeOrderByEventTimestampDesc(@Param("loanId") String loanId, @Param("eventType") LoanEventHistoryEntity.EventType eventType);
    
    @Query("SELECT COUNT(leh) FROM LoanEventHistoryEntity leh WHERE leh.loan.loanId = :loanId")
    long countByLoanLoanId(@Param("loanId") String loanId);
    
    @Query("SELECT leh FROM LoanEventHistoryEntity leh WHERE leh.loan.loanId = :loanId ORDER BY leh.changeDate DESC")
    List<LoanEventHistoryEntity> findRecentEventsByLoanId(@Param("loanId") String loanId, org.springframework.data.domain.Pageable pageable);
}

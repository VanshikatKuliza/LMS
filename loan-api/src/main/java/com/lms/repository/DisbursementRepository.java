package com.lms.repository;

import com.lms.entity.DisbursementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisbursementRepository extends JpaRepository<DisbursementEntity, Long> {
    
    @Query("SELECT d FROM DisbursementEntity d WHERE d.loan.loanId = :loanId ORDER BY d.disbursementDate ASC")
    List<DisbursementEntity> findByLoanLoanIdOrderByDisbursementDateAsc(@Param("loanId") String loanId);
    
    @Query("SELECT d FROM DisbursementEntity d WHERE d.loan.loanId = :loanId ORDER BY d.createdAt DESC")
    List<DisbursementEntity> findByLoanLoanIdOrderByCreatedAtDesc(@Param("loanId") String loanId);
    
    @Query("SELECT COALESCE(SUM(d.disbursedAmount), 0) FROM DisbursementEntity d WHERE d.loan.loanId = :loanId")
    java.math.BigDecimal getTotalDisbursedAmount(@Param("loanId") String loanId);
    
    @Query("SELECT COALESCE(SUM(d.disbursedAmount), 0) FROM DisbursementEntity d WHERE d.loan.loanId = :loanId AND d.isActual = true")
    java.math.BigDecimal getTotalActualDisbursedAmount(@Param("loanId") String loanId);
    
    @Query("SELECT d FROM DisbursementEntity d WHERE d.loan.loanId = :loanId AND d.isActual = true ORDER BY d.disbursementDate ASC")
    List<DisbursementEntity> findActualDisbursementsByLoanId(@Param("loanId") String loanId);
    
    @Query("SELECT d FROM DisbursementEntity d WHERE d.loan.loanId = :loanId AND d.isActual = false ORDER BY d.disbursementDate ASC")
    List<DisbursementEntity> findPlannedDisbursementsByLoanId(@Param("loanId") String loanId);
    
    @Query("SELECT COUNT(d) FROM DisbursementEntity d WHERE d.loan.loanId = :loanId")
    long countByLoanLoanId(@Param("loanId") String loanId);
    
    @Query("SELECT d FROM DisbursementEntity d WHERE d.loan.loanId = :loanId AND d.isActual = true ORDER BY d.disbursementDate ASC")
    List<DisbursementEntity> findByLoanLoanIdAndIsActualTrueOrderByDisbursementDateAsc(@Param("loanId") String loanId);
    
    @Query("SELECT d FROM DisbursementEntity d WHERE d.loan.loanId = :loanId AND d.isActual = false ORDER BY d.disbursementDate ASC")
    List<DisbursementEntity> findByLoanLoanIdAndIsActualFalseOrderByDisbursementDateAsc(@Param("loanId") String loanId);
}

package com.lms.repository;

import com.lms.entity.LoanChargeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanChargeRepository extends JpaRepository<LoanChargeEntity, Long> {
    
    @Query("SELECT lc FROM LoanChargeEntity lc WHERE lc.loan.loanId = :loanId ORDER BY lc.createdAt DESC")
    List<LoanChargeEntity> findByLoanLoanIdOrderByCreatedAtDesc(@Param("loanId") String loanId);
    
    @Query("SELECT lc FROM LoanChargeEntity lc WHERE lc.loan.loanId = :loanId ORDER BY lc.chargeDate DESC")
    List<LoanChargeEntity> findByLoanLoanIdOrderByChargeDateDesc(@Param("loanId") String loanId);
    
    @Query("SELECT lc FROM LoanChargeEntity lc WHERE lc.loan.loanId = :loanId AND lc.chargeType = :chargeType ORDER BY lc.createdAt DESC")
    List<LoanChargeEntity> findByLoanLoanIdAndChargeTypeOrderByCreatedAtDesc(@Param("loanId") String loanId, @Param("chargeType") LoanChargeEntity.ChargeType chargeType);
    
    @Query("SELECT COALESCE(SUM(lc.amount), 0) FROM LoanChargeEntity lc WHERE lc.loan.loanId = :loanId")
    java.math.BigDecimal getTotalChargesAmount(@Param("loanId") String loanId);
    
    @Query("SELECT COALESCE(SUM(lc.amount), 0) FROM LoanChargeEntity lc WHERE lc.loan.loanId = :loanId AND lc.chargeType = :chargeType")
    java.math.BigDecimal getTotalChargesAmountByType(@Param("loanId") String loanId, @Param("chargeType") LoanChargeEntity.ChargeType chargeType);
}

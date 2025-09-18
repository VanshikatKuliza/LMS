package com.lms.repository;

import com.lms.entity.RatePhaseEntityV2;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RatePhaseRepositoryV2 extends JpaRepository<RatePhaseEntityV2, Long> {
    
    @Query("SELECT rp FROM RatePhaseEntityV2 rp WHERE rp.loan.loanId = :loanId ORDER BY rp.effectiveFrom ASC")
    List<RatePhaseEntityV2> findByLoanLoanIdOrderByEffectiveFromAsc(@Param("loanId") String loanId);
    
    @Query("SELECT rp FROM RatePhaseEntityV2 rp WHERE rp.loan.loanId = :loanId AND rp.effectiveTo IS NULL")
    Optional<RatePhaseEntityV2> findCurrentActivePhase(@Param("loanId") String loanId);
    
    @Query("SELECT rp FROM RatePhaseEntityV2 rp WHERE rp.loan.loanId = :loanId AND rp.effectiveFrom <= :date AND (rp.effectiveTo IS NULL OR rp.effectiveTo >= :date)")
    Optional<RatePhaseEntityV2> findPhaseForDate(@Param("loanId") String loanId, @Param("date") LocalDate date);
    
    @Query("SELECT COUNT(rp) FROM RatePhaseEntityV2 rp WHERE rp.loan.loanId = :loanId")
    long countByLoanLoanId(@Param("loanId") String loanId);
}

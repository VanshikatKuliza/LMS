package com.lms.service;

import com.lms.dto.RatePhaseRequest;
import com.lms.entity.RatePhaseEntityV2;
import com.lms.entity.LoanEntityV2;
import com.lms.exception.LoanNotFoundException;
import com.lms.repository.RatePhaseRepositoryV2;
import com.lms.repository.LoanRepositoryV2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RatePhaseService {
    
    private static final Logger logger = LoggerFactory.getLogger(RatePhaseService.class);
    
    @Autowired
    private RatePhaseRepositoryV2 ratePhaseRepository;
    
    @Autowired
    private LoanRepositoryV2 loanRepository;
    
    @Autowired
    private LoanCalculationService loanCalculationService;
    
    /**
     * Create a new rate phase for a loan
     */
    public RatePhaseEntityV2 createRatePhase(RatePhaseRequest request) {
        logger.info("Creating rate phase for loan: {}", request.getLoanId());
        
        // Validate loan exists
        LoanEntityV2 loan = loanRepository.findById(request.getLoanId())
            .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + request.getLoanId()));
        
        // Create rate phase entity
        RatePhaseEntityV2 ratePhase = new RatePhaseEntityV2();
        ratePhase.setLoan(loan);
        ratePhase.setEffectiveFrom(LocalDate.now()); // Default to current date
        ratePhase.setBenchmark(request.getBenchmark());
        ratePhase.setBenchmarkRate(BigDecimal.valueOf(request.getBenchmarkRate()));
        ratePhase.setSpread(BigDecimal.valueOf(request.getSpread()));
        ratePhase.setFinalRate(BigDecimal.valueOf(request.getFinalRate()));
        ratePhase.setCreatedAt(LocalDateTime.now());
        ratePhase.setCreatedBy(request.getCreatedBy());
        
        // Save rate phase
        ratePhase = ratePhaseRepository.save(ratePhase);
        
        // Trigger loan recalculation
        loanCalculationService.recalculateLoan(request.getLoanId());
        
        logger.info("Rate phase created successfully with ID: {}", ratePhase.getRatePhaseId());
        return ratePhase;
    }
    
    /**
     * Get all rate phases for a loan
     */
    public List<RatePhaseEntityV2> getRatePhasesByLoan(String loanId) {
        logger.info("Retrieving rate phases for loan: {}", loanId);
        
        // Validate loan exists
        if (!loanRepository.existsById(loanId)) {
            throw new LoanNotFoundException("Loan not found: " + loanId);
        }
        
        return ratePhaseRepository.findByLoanLoanIdOrderByEffectiveFromAsc(loanId);
    }
    
    /**
     * Update rate phase
     */
    public RatePhaseEntityV2 updateRatePhase(Long ratePhaseId, RatePhaseRequest request) {
        logger.info("Updating rate phase: {}", ratePhaseId);
        
        RatePhaseEntityV2 ratePhase = ratePhaseRepository.findById(ratePhaseId)
            .orElseThrow(() -> new RuntimeException("Rate phase not found: " + ratePhaseId));
        
        ratePhase.setEffectiveFrom(LocalDate.now()); // Default to current date
        ratePhase.setBenchmark(request.getBenchmark());
        ratePhase.setBenchmarkRate(BigDecimal.valueOf(request.getBenchmarkRate()));
        ratePhase.setSpread(BigDecimal.valueOf(request.getSpread()));
        ratePhase.setFinalRate(BigDecimal.valueOf(request.getFinalRate()));
        ratePhase.setUpdatedAt(LocalDateTime.now());
        ratePhase.setUpdatedBy(request.getCreatedBy());
        
        ratePhase = ratePhaseRepository.save(ratePhase);
        
        // Trigger loan recalculation
        loanCalculationService.recalculateLoan(ratePhase.getLoan().getLoanId());
        
        logger.info("Rate phase updated successfully: {}", ratePhaseId);
        return ratePhase;
    }
}

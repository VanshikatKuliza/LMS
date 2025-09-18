package com.lms.service;

import com.lms.dto.DisbursementRequest;
import com.lms.entity.DisbursementEntity;
import com.lms.entity.LoanEntityV2;
import com.lms.exception.LoanNotFoundException;
import com.lms.repository.DisbursementRepository;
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
public class DisbursementService {
    
    private static final Logger logger = LoggerFactory.getLogger(DisbursementService.class);
    
    @Autowired
    private DisbursementRepository disbursementRepository;
    
    @Autowired
    private LoanRepositoryV2 loanRepository;
    
    @Autowired
    private LoanCalculationService loanCalculationService;
    
    /**
     * Create a new disbursement for a loan
     */
    public DisbursementEntity createDisbursement(DisbursementRequest request) {
        logger.info("=== DISBURSEMENT DEBUG: Starting disbursement creation ===");
        logger.info("Request details: loanId={}, amount={}, date={}, mode={}", 
                   request.getLoanId(), request.getAmount(), request.getDisbursementDate(), request.getMode());
        logger.info("Request disbursedAmount: {}", request.getDisbursedAmount());
        logger.info("Request beneficiaryAccount: {}", request.getBeneficiaryAccount());
        logger.info("Request referenceNumber: {}", request.getReferenceNumber());
        logger.info("Request remarks: {}", request.getRemarks());
        logger.info("Request createdBy: {}", request.getCreatedBy());
        
        // Validate loan exists
        logger.info("DISBURSEMENT DEBUG: Validating loan exists for ID: {}", request.getLoanId());
        LoanEntityV2 loan = loanRepository.findById(request.getLoanId())
            .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + request.getLoanId()));
        logger.info("DISBURSEMENT DEBUG: Loan found - ID: {}, Sanction Amount: {}", 
                   loan.getLoanId(), loan.getSanctionAmount());
        
        // Check for potential NaN sources
        if (request.getDisbursedAmount() == null) {
            logger.error("DISBURSEMENT DEBUG: ERROR - Disbursed amount is NULL!");
            throw new IllegalArgumentException("Disbursed amount cannot be null");
        }
        
        if (request.getDisbursedAmount().compareTo(BigDecimal.ZERO) <= 0) {
            logger.error("DISBURSEMENT DEBUG: ERROR - Disbursed amount is zero or negative: {}", 
                        request.getDisbursedAmount());
            throw new IllegalArgumentException("Disbursed amount must be positive");
        }
        
        logger.info("DISBURSEMENT DEBUG: Amount validation passed - Amount: {}", request.getDisbursedAmount());
        
        // Create disbursement entity
        logger.info("DISBURSEMENT DEBUG: Creating disbursement entity...");
        DisbursementEntity disbursement = new DisbursementEntity();
        disbursement.setLoan(loan);
        disbursement.setAmount(request.getDisbursedAmount());
        disbursement.setDisbursementDate(request.getDisbursementDate());
        disbursement.setMode(request.getMode());
        disbursement.setBeneficiaryAccount(request.getBeneficiaryAccount());
        disbursement.setReferenceNumber(request.getReferenceNumber());
        disbursement.setRemarks(request.getRemarks());
        disbursement.setCreatedAt(LocalDateTime.now());
        disbursement.setCreatedBy(request.getCreatedBy());
        
        // Set isActual flag - all manually added disbursements are actual by default
        boolean isActual = true; // Default to actual for manual disbursements
        
        // Only mark as planned if it's explicitly from loan configuration
        if (request.getRemarks() != null && request.getRemarks().toLowerCase().contains("loan configuration")) {
            isActual = false; // Mark loan configuration disbursements as planned
            logger.info("DISBURSEMENT DEBUG: Marking as planned disbursement (loan configuration)");
        }
        
        disbursement.setIsActual(isActual);
        logger.info("DISBURSEMENT DEBUG: isActual flag set to: {}", isActual);
        
        logger.info("DISBURSEMENT DEBUG: Entity created - Amount set to: {}", disbursement.getAmount());
        
        // Calculate cumulative balance
        logger.info("DISBURSEMENT DEBUG: Calculating cumulative balance...");
        try {
            BigDecimal totalDisbursed = getTotalDisbursedAmount(request.getLoanId());
            logger.info("DISBURSEMENT DEBUG: Previous total disbursed: {}", totalDisbursed);
            BigDecimal newCumulativeBalance = totalDisbursed.add(request.getDisbursedAmount());
            disbursement.setCumulativeBalance(newCumulativeBalance);
            logger.info("DISBURSEMENT DEBUG: Cumulative balance calculated: {}", newCumulativeBalance);
        } catch (Exception e) {
            logger.error("DISBURSEMENT DEBUG: Error calculating cumulative balance, setting to disbursed amount: {}", e.getMessage());
            disbursement.setCumulativeBalance(request.getDisbursedAmount());
        }
        
        // Save disbursement
        logger.info("DISBURSEMENT DEBUG: Saving disbursement to database...");
        disbursement = disbursementRepository.save(disbursement);
        logger.info("DISBURSEMENT DEBUG: Disbursement saved with ID: {}", disbursement.getDisbursementId());
        
        // Trigger loan recalculation
        logger.info("DISBURSEMENT DEBUG: Triggering loan recalculation for loan: {}", request.getLoanId());
        try {
            loanCalculationService.recalculateLoan(request.getLoanId());
            logger.info("DISBURSEMENT DEBUG: Loan recalculation completed successfully");
        } catch (Exception e) {
            logger.error("DISBURSEMENT DEBUG: ERROR during loan recalculation: {}", e.getMessage(), e);
            // Don't fail the disbursement creation if recalculation fails
        }
        
        logger.info("=== DISBURSEMENT DEBUG: Disbursement creation completed successfully ===");
        logger.info("Final disbursement details: ID={}, Amount={}, Date={}", 
                   disbursement.getDisbursementId(), disbursement.getAmount(), disbursement.getDisbursementDate());
        
        return disbursement;
    }
    
    /**
     * Get all disbursements for a loan
     */
    public List<DisbursementEntity> getDisbursementsByLoan(String loanId) {
        logger.info("Retrieving disbursements for loan: {}", loanId);
        
        // Validate loan exists
        if (!loanRepository.existsById(loanId)) {
            throw new LoanNotFoundException("Loan not found: " + loanId);
        }
        
        return disbursementRepository.findByLoanLoanIdOrderByDisbursementDateAsc(loanId);
    }
    
    /**
     * Get total disbursed amount for a loan
     */
    public BigDecimal getTotalDisbursedAmount(String loanId) {
        logger.info("DISBURSEMENT DEBUG: Calculating total disbursed amount for loan: {}", loanId);
        
        try {
            // Use repository method for better performance
            BigDecimal total = disbursementRepository.getTotalDisbursedAmount(loanId);
            logger.info("DISBURSEMENT DEBUG: Total disbursed amount from repository: {}", total);
            return total != null ? total : BigDecimal.ZERO;
        } catch (Exception e) {
            logger.error("DISBURSEMENT DEBUG: Error getting total from repository, falling back to stream calculation: {}", e.getMessage());
            List<DisbursementEntity> disbursements = getDisbursementsByLoan(loanId);
            BigDecimal total = disbursements.stream()
                .map(DisbursementEntity::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            logger.info("DISBURSEMENT DEBUG: Total disbursed amount from stream: {}", total);
            return total;
        }
    }
    
    /**
     * Update disbursement
     */
    public DisbursementEntity updateDisbursement(Long disbursementId, DisbursementRequest request) {
        logger.info("Updating disbursement: {}", disbursementId);
        
        DisbursementEntity disbursement = disbursementRepository.findById(disbursementId)
            .orElseThrow(() -> new RuntimeException("Disbursement not found: " + disbursementId));
        
        disbursement.setAmount(BigDecimal.valueOf(request.getAmount()));
        disbursement.setDisbursementDate(request.getDisbursementDate());
        disbursement.setDescription(request.getDescription());
        disbursement.setUpdatedAt(LocalDateTime.now());
        disbursement.setUpdatedBy(request.getCreatedBy());
        
        disbursement = disbursementRepository.save(disbursement);
        
        // Trigger loan recalculation
        loanCalculationService.recalculateLoan(disbursement.getLoan().getLoanId());
        
        logger.info("Disbursement updated successfully: {}", disbursementId);
        return disbursement;
    }
}

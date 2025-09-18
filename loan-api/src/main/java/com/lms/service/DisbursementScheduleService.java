package com.lms.service;

import com.lms.dto.*;
import com.lms.entity.*;
import com.lms.repository.*;
import com.lms.exception.LoanNotFoundException;
import com.lms.exception.ValidationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DisbursementScheduleService {
    
    private static final Logger logger = LoggerFactory.getLogger(DisbursementScheduleService.class);
    
    @Autowired
    private LoanRepositoryV2 loanRepository;
    
    @Autowired
    private DisbursementRepository disbursementRepository;
    
    @Autowired
    private KFSService kfsService;
    
    /**
     * Get complete disbursement schedule with actual and future disbursements separated
     */
    public DisbursementScheduleResponse getDisbursementSchedule(String loanId) {
        logger.info("Getting disbursement schedule for loan: {}", loanId);
        
        // Validate loan exists
        LoanEntityV2 loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + loanId));
        
        // Get all disbursements
        List<DisbursementEntity> allDisbursements = disbursementRepository
            .findByLoanLoanIdOrderByDisbursementDateAsc(loanId);
        
        // Separate actual and future disbursements
        LocalDate today = LocalDate.now();
        
        List<DisbursementResponseDTO> actualDisbursements = allDisbursements.stream()
            .filter(d -> d.getIsActual())  // Only use isActual flag, not date
            .map(DisbursementResponseDTO::new)
            .collect(Collectors.toList());
        
        List<DisbursementResponseDTO> futureDisbursements = allDisbursements.stream()
            .filter(d -> !d.getIsActual())  // Only use isActual flag, not date
            .map(DisbursementResponseDTO::new)
            .collect(Collectors.toList());
        
        // Auto-adjust planned disbursements based on actual disbursements
        BigDecimal totalActualDisbursed = actualDisbursements.stream()
            .map(DisbursementResponseDTO::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalFuturePlanned = futureDisbursements.stream()
            .map(DisbursementResponseDTO::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal remainingAmount = loan.getSanctionAmount().subtract(totalActualDisbursed);
        
        // If actual disbursements reach or exceed sanctioned amount, remove all planned disbursements
        if (remainingAmount.compareTo(BigDecimal.ZERO) <= 0) {
            logger.info("Actual disbursements reach sanctioned amount. Removing all planned disbursements for loan: {}", loanId);
            futureDisbursements.clear();
        } else {
            // If there's remaining amount and no existing planned disbursements, create a default planned disbursement
            if (futureDisbursements.isEmpty()) {
                DisbursementResponseDTO plannedDisbursement = new DisbursementResponseDTO();
                plannedDisbursement.setAmount(remainingAmount);
                plannedDisbursement.setDisbursedAmount(remainingAmount);
                plannedDisbursement.setDisbursementDate(today.plusDays(30)); // Default to 30 days from now
                plannedDisbursement.setMode("NEFT");
                plannedDisbursement.setDescription("Remaining disbursement amount");
                plannedDisbursement.setLoanId(loanId);
                futureDisbursements.add(plannedDisbursement);
            } else {
                // Adjust existing planned disbursements to match remaining amount
                BigDecimal totalPlannedNeeded = remainingAmount;
                if (totalFuturePlanned.compareTo(totalPlannedNeeded) != 0) {
                    logger.info("Adjusting planned disbursements from {} to {} for loan: {}", 
                        totalFuturePlanned, totalPlannedNeeded, loanId);
                    
                    // If we have only one planned disbursement, adjust its amount
                    if (futureDisbursements.size() == 1) {
                        DisbursementResponseDTO plannedDisbursement = futureDisbursements.get(0);
                        plannedDisbursement.setAmount(totalPlannedNeeded);
                        plannedDisbursement.setDisbursedAmount(totalPlannedNeeded);
                    }
                    // For multiple planned disbursements, proportionally adjust them
                    else if (futureDisbursements.size() > 1 && totalFuturePlanned.compareTo(BigDecimal.ZERO) > 0) {
                        for (DisbursementResponseDTO plannedDisbursement : futureDisbursements) {
                            BigDecimal proportion = plannedDisbursement.getAmount().divide(totalFuturePlanned, 4, BigDecimal.ROUND_HALF_UP);
                            BigDecimal adjustedAmount = totalPlannedNeeded.multiply(proportion);
                            plannedDisbursement.setAmount(adjustedAmount);
                            plannedDisbursement.setDisbursedAmount(adjustedAmount);
                        }
                    }
                }
            }
        }
        
        // Calculate summary
        DisbursementScheduleResponse.DisbursementSummary summary = calculateDisbursementSummary(loan, actualDisbursements, futureDisbursements);
        
        return new DisbursementScheduleResponse(loanId, actualDisbursements, futureDisbursements, summary);
    }
    
    /**
     * Update future disbursement schedule with validation and KFS regeneration
     */
    public DisbursementScheduleResponse updateFutureDisbursements(String loanId, DisbursementScheduleUpdateRequest request) {
        logger.info("Updating future disbursements for loan: {}", loanId);
        
        // Validate loan exists
        LoanEntityV2 loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + loanId));
        
        // Validate the update request
        validateDisbursementUpdate(loan, request);
        
        // Get current actual disbursements (locked)
        List<DisbursementEntity> actualDisbursements = disbursementRepository
            .findByLoanLoanIdAndIsActualTrueOrderByDisbursementDateAsc(loanId);
        
        // Remove existing future disbursements
        List<DisbursementEntity> existingFutureDisbursements = disbursementRepository
            .findByLoanLoanIdAndIsActualFalseOrderByDisbursementDateAsc(loanId);
        
        logger.info("Removing {} existing future disbursements", existingFutureDisbursements.size());
        disbursementRepository.deleteAll(existingFutureDisbursements);
        
        // Create new future disbursements
        List<DisbursementEntity> newFutureDisbursements = request.getFutureDisbursements().stream()
            .map(futureRequest -> createDisbursementEntity(loan, futureRequest, request.getUpdatedBy()))
            .collect(Collectors.toList());
        
        logger.info("Creating {} new future disbursements", newFutureDisbursements.size());
        disbursementRepository.saveAll(newFutureDisbursements);
        
        // Trigger KFS regeneration
        try {
            kfsService.autoGenerateKFS(loanId, KFSTriggerEvent.DISBURSEMENT_CHANGE, request.getUpdatedBy());
            logger.info("KFS regenerated successfully for loan: {}", loanId);
        } catch (Exception e) {
            logger.error("Failed to regenerate KFS for loan {}: {}", loanId, e.getMessage());
            // Don't fail the entire operation if KFS generation fails
        }
        
        // Return updated schedule
        return getDisbursementSchedule(loanId);
    }
    
    /**
     * Validate disbursement update request
     */
    private void validateDisbursementUpdate(LoanEntityV2 loan, DisbursementScheduleUpdateRequest request) {
        logger.info("Validating disbursement update for loan: {}", loan.getLoanId());
        
        // Calculate total actual disbursed amount
        BigDecimal totalActualDisbursed = disbursementRepository
            .findByLoanLoanIdAndIsActualTrueOrderByDisbursementDateAsc(loan.getLoanId())
            .stream()
            .map(DisbursementEntity::getDisbursedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate total future planned amount
        BigDecimal totalFuturePlanned = request.getFutureDisbursements().stream()
            .map(FutureDisbursementRequest::getDisbursedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Validate total doesn't exceed sanction amount
        BigDecimal totalAmount = totalActualDisbursed.add(totalFuturePlanned);
        if (totalAmount.compareTo(loan.getSanctionAmount()) > 0) {
            throw new ValidationException(
                String.format("Total disbursement amount (₹%s) exceeds sanctioned amount (₹%s). " +
                             "Actual: ₹%s, Future: ₹%s", 
                             totalAmount, loan.getSanctionAmount(), totalActualDisbursed, totalFuturePlanned));
        }
        
        // Note: Removed date validation to allow planned disbursements with any date
        // This allows users to set planned disbursement dates in the past, present, or future
        // as needed for loan management flexibility
        
        // Validate disbursement amounts are positive
        for (FutureDisbursementRequest futureRequest : request.getFutureDisbursements()) {
            if (futureRequest.getDisbursedAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("Disbursement amounts must be positive");
            }
        }
        
        logger.info("Disbursement update validation passed for loan: {}", loan.getLoanId());
    }
    
    /**
     * Create disbursement entity from request
     */
    private DisbursementEntity createDisbursementEntity(LoanEntityV2 loan, FutureDisbursementRequest request, String createdBy) {
        DisbursementEntity disbursement = new DisbursementEntity();
        disbursement.setLoan(loan);
        disbursement.setDisbursedAmount(request.getDisbursedAmount());
        disbursement.setDisbursementDate(request.getDisbursementDate());
        disbursement.setMode(request.getMode());
        disbursement.setBeneficiaryAccount(request.getBeneficiaryAccount());
        disbursement.setReferenceNumber(request.getReferenceNumber());
        disbursement.setRemarks(request.getRemarks());
        disbursement.setIsActual(false); // Future disbursements are planned
        disbursement.setCreatedAt(LocalDateTime.now());
        disbursement.setCreatedBy(createdBy);
        
        return disbursement;
    }
    
    /**
     * Calculate disbursement summary
     */
    private DisbursementScheduleResponse.DisbursementSummary calculateDisbursementSummary(
            LoanEntityV2 loan, 
            List<DisbursementResponseDTO> actualDisbursements, 
            List<DisbursementResponseDTO> futureDisbursements) {
        
        BigDecimal sanctionAmount = loan.getSanctionAmount();
        
        BigDecimal totalActualDisbursed = actualDisbursements.stream()
            .map(DisbursementResponseDTO::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalFuturePlanned = futureDisbursements.stream()
            .map(DisbursementResponseDTO::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Remaining amount should only consider actual disbursements, not planned ones
        // Planned disbursements are just intentions and shouldn't reduce available amount for actual disbursements
        BigDecimal remainingAmount = sanctionAmount.subtract(totalActualDisbursed);
        boolean isFullyDisbursed = totalActualDisbursed.compareTo(sanctionAmount) >= 0;
        
        return new DisbursementScheduleResponse.DisbursementSummary(
            sanctionAmount, totalActualDisbursed, totalFuturePlanned, remainingAmount, isFullyDisbursed);
    }
    
    /**
     * Mark a planned disbursement as actual (when disbursement is made)
     */
    public DisbursementEntity markDisbursementAsActual(String loanId, Long disbursementId, String updatedBy) {
        logger.info("Marking disbursement {} as actual for loan: {}", disbursementId, loanId);
        
        DisbursementEntity disbursement = disbursementRepository.findById(disbursementId)
            .orElseThrow(() -> new RuntimeException("Disbursement not found: " + disbursementId));
        
        if (!disbursement.getLoan().getLoanId().equals(loanId)) {
            throw new ValidationException("Disbursement does not belong to the specified loan");
        }
        
        if (disbursement.getIsActual()) {
            throw new ValidationException("Disbursement is already marked as actual");
        }
        
        // Mark as actual
        disbursement.setIsActual(true);
        disbursement.setUpdatedAt(LocalDateTime.now());
        disbursement.setUpdatedBy(updatedBy);
        
        // Calculate cumulative balance
        BigDecimal previousTotal = disbursementRepository.getTotalDisbursedAmount(loanId);
        BigDecimal cumulativeBalance = previousTotal.add(disbursement.getDisbursedAmount());
        disbursement.setCumulativeBalance(cumulativeBalance);
        
        disbursement = disbursementRepository.save(disbursement);
        
        // Trigger KFS regeneration
        try {
            kfsService.autoGenerateKFS(loanId, KFSTriggerEvent.DISBURSEMENT_CHANGE, updatedBy);
            logger.info("KFS regenerated after marking disbursement as actual for loan: {}", loanId);
        } catch (Exception e) {
            logger.error("Failed to regenerate KFS after marking disbursement as actual for loan {}: {}", loanId, e.getMessage());
        }
        
        return disbursement;
    }
}

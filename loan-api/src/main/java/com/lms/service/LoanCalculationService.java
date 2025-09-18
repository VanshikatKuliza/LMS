package com.lms.service;

import com.lms.dto.*;
import com.lms.dto.KeyFactSheetResponse.FinancialSummary;
import com.lms.entity.*;
import com.lms.repository.*;
import com.lms.model.EMILoan;
import com.lms.model.RatePhase;
import com.lms.model.CompoundingFrequency;
import com.lms.exception.*;
import java.util.stream.Collectors;
import java.util.ArrayList;
import com.lms.model.LoanSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
@Transactional
public class LoanCalculationService {
    
    private static final Logger logger = LoggerFactory.getLogger(LoanCalculationService.class);
    
    @Autowired
    private LoanRepositoryV2 loanRepository;
    
    @Autowired
    private RatePhaseRepositoryV2 ratePhaseRepository;
    
    @Autowired
    private DisbursementRepository disbursementRepository;
    
    // Removed LoanService dependency - using direct entity operations
    
    /**
     * Generate Key Fact Sheet for a loan
     */
    public KeyFactSheetResponse generateKeyFactSheet(String loanId) {
        logger.info("Generating Key Fact Sheet for loan: {}", loanId);
        
        try {
            // Get loan with all details
            LoanEntityV2 loan = loanRepository.findLoanWithDetails(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + loanId));
        
        // Get rate phases and disbursements
        List<RatePhaseEntityV2> ratePhases = ratePhaseRepository.findByLoanLoanIdOrderByEffectiveFromAsc(loanId);
        List<DisbursementEntity> disbursements = disbursementRepository.findByLoanLoanIdOrderByDisbursementDateAsc(loanId);
        
        // Convert to EMI loan model for calculation
        EMILoan emiLoan = convertToEMILoan(loan, ratePhases, disbursements);
        
        // Calculate loan by running simulation
        emiLoan.simulate();
        LoanSummary summary = emiLoan.getLoanSummary();
        
        // Calculate APR (simplified calculation)
        double apr = ratePhases.isEmpty() ? 0.0 : ratePhases.get(0).getFinalRate().doubleValue();
        
        // Create BasicLoanInfo
        BasicLoanInfo basicLoanInfo = new BasicLoanInfo(
            loan.getSanctionAmount().doubleValue(),
            loan.getTenureMonths(),
            loan.getLoanType().toString(),
            loan.getSanctionedDate().toString(),
            loan.getSanctionedDate().plusMonths(loan.getTenureMonths()).toString()
        );
        
        // Create FinancialSummary
        FinancialSummary financialSummary = new FinancialSummary(
            summary.getTotalAmountPaid(),
            summary.getTotalInterestPaid(),
            summary.getPreEmiInterestPaid(),
            summary.getRegularEmiInterestPaid(),
            apr
        );
        
        // Generate comprehensive KFS response
        return new KeyFactSheetResponse(
            loanId,
            basicLoanInfo,
            null, // InstallmentDetails - can be added later
            null, // InterestRateInfo - can be added later
            null, // DisbursalSchedule - can be added later
            financialSummary,
            null, // AmortizationSchedule - can be added later
            java.time.LocalDateTime.now().toString()
        );
        
        } catch (Exception e) {
            logger.error("Error generating Key Fact Sheet for loan {}: {}", loanId, e.getMessage(), e);
            throw new LoanCalculationException("Failed to generate Key Fact Sheet: " + e.getMessage(), e);
        }
    }
    
    /**
     * Generate Amortization Schedule for a loan
     */
    public List<AmortizationEntryResponse> generateAmortizationSchedule(String loanId) {
        logger.info("=== SCHEDULE DEBUG: Generating amortization schedule for loan: {} ===", loanId);
        
        try {
            // Get loan with all details
            LoanEntityV2 loan = loanRepository.findLoanWithDetails(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + loanId));
            
            logger.info("SCHEDULE DEBUG: Loan found - Principal: {}, Tenure: {}", 
                       loan.getSanctionAmount(), loan.getTenureMonths());
        
        // Get rate phases and disbursements
        List<RatePhaseEntityV2> ratePhases = ratePhaseRepository.findByLoanLoanIdOrderByEffectiveFromAsc(loanId);
        List<DisbursementEntity> disbursements = disbursementRepository.findByLoanLoanIdOrderByDisbursementDateAsc(loanId);
        
        logger.info("SCHEDULE DEBUG: Rate phases: {}, Disbursements: {}", 
                   ratePhases.size(), disbursements.size());
        
        // Convert to EMI loan model for calculation
        EMILoan emiLoan = convertToEMILoan(loan, ratePhases, disbursements);
        
        logger.info("SCHEDULE DEBUG: EMILoan created - Principal: {}, Tenure: {}", 
                   emiLoan.getPrincipal(), emiLoan.getTotalMonths());
        
        // Generate amortization schedule by running simulation
        emiLoan.simulate();
        List<com.lms.model.AmortizationEntry> schedule = emiLoan.getAmortizationSchedule();
        
        logger.info("SCHEDULE DEBUG: Generated schedule entries: {}", schedule.size());
        
        // Convert to response DTOs
        return schedule.stream().map(entry -> new AmortizationEntryResponse(
            entry.getMonth(),
            entry.getOpeningBalance(),
            entry.getInterest(),
            entry.getPrincipalPayment(),
            entry.getEmiPayment(),
            entry.getClosingBalance()
        )).collect(Collectors.toList());
        
        } catch (Exception e) {
            logger.error("Error generating amortization schedule for loan {}: {}", loanId, e.getMessage(), e);
            throw new LoanCalculationException("Failed to generate amortization schedule: " + e.getMessage(), e);
        }
    }
    
    /**
     * Calculate loan with current parameters and return summary
     */
    public LoanCalculationResponse calculateLoan(String loanId) {
        logger.info("Calculating loan summary for loan: {}", loanId);
        
        try {
            // Get loan with all details
            LoanEntityV2 loan = loanRepository.findLoanWithDetails(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + loanId));
        
        // Get rate phases and disbursements
        List<RatePhaseEntityV2> ratePhases = ratePhaseRepository.findByLoanLoanIdOrderByEffectiveFromAsc(loanId);
        List<DisbursementEntity> disbursements = disbursementRepository.findByLoanLoanIdOrderByDisbursementDateAsc(loanId);
        
        // Convert to EMI loan model for calculation
        EMILoan emiLoan = convertToEMILoan(loan, ratePhases, disbursements);
        
        // Calculate loan by running simulation
        emiLoan.simulate();
        LoanSummary summary = emiLoan.getLoanSummary();
        
        // Calculate monthly EMI (simplified - use first EMI from schedule)
        List<com.lms.model.AmortizationEntry> schedule = emiLoan.getAmortizationSchedule();
        double monthlyEmi = schedule.isEmpty() ? 0.0 : schedule.get(0).getEmiPayment();
        
        // Calculate APR (simplified)
        double apr = ratePhases.isEmpty() ? 0.0 : ratePhases.get(0).getFinalRate().doubleValue();
        
        // Create summary response
        LoanSummaryResponse summaryResponse = new LoanSummaryResponse(
            summary.getTotalPrincipalPaid(), // totalPrincipal
            summary.getTotalInterestPaid(), // totalInterest
            summary.getTotalAmountPaid(), // totalAmountPaid
            summary.getPreEmiInterestPaid(), // preEmiInterestPaid
            summary.getRegularEmiInterestPaid(), // regularEmiInterestPaid
            summary.getBalloonPayment(), // balloonPayment
            apr // apr
        );
        
        // Return comprehensive calculation response
        return new LoanCalculationResponse(loanId, "SUCCESS", 
                                         "Loan calculation completed", summaryResponse);
        
        } catch (Exception e) {
            logger.error("Error calculating loan summary for loan {}: {}", loanId, e.getMessage(), e);
            throw new LoanCalculationException("Failed to calculate loan: " + e.getMessage(), e);
        }
    }
    
    /**
     * Convert database entities to EMI loan model for calculation
     */
    private EMILoan convertToEMILoan(LoanEntityV2 loan, List<RatePhaseEntityV2> ratePhases, List<DisbursementEntity> disbursements) {
        // Extract loan parameters - throw error if essential fields are null
        if (loan.getSanctionAmount() == null) {
            throw new IllegalArgumentException("Loan sanction amount cannot be null for loan: " + loan.getLoanId());
        }
        
        // Use full sanction amount as principal for EMI calculation, disbursements will be handled in phases
        Double principal = loan.getSanctionAmount().doubleValue();
        logger.info("SCHEDULE DEBUG: Using sanction amount as principal: {} for EMI calculation", principal);
        
        if (loan.getTenureMonths() == null) {
            throw new IllegalArgumentException("Loan tenure cannot be null for loan: " + loan.getLoanId());
        }
        Integer tenureMonths = loan.getTenureMonths();
        
        // Use earliest disbursement date as start date, fallback to sanctioned date or rate phase date
        java.time.LocalDate startDate;
        if (disbursements != null && !disbursements.isEmpty()) {
            startDate = disbursements.stream()
                .map(DisbursementEntity::getDisbursementDate)
                .filter(date -> date != null)
                .min(java.time.LocalDate::compareTo)
                .orElse(loan.getSanctionedDate() != null ? loan.getSanctionedDate() : 
                       (!ratePhases.isEmpty() ? ratePhases.get(0).getEffectiveFrom() : java.time.LocalDate.now()));
            logger.info("SCHEDULE DEBUG: Using earliest disbursement date as start date: {}", startDate);
        } else {
            startDate = loan.getSanctionedDate() != null ? loan.getSanctionedDate() :
                       (!ratePhases.isEmpty() ? ratePhases.get(0).getEffectiveFrom() : java.time.LocalDate.now());
            logger.info("SCHEDULE DEBUG: No disbursements found, using sanctioned date as start date: {}", startDate);
        }
        
        // Create EMI loan using year/month constructor
        System.out.println("DEBUG: Creating EMILoan - Principal: " + principal + 
                         ", Tenure: " + tenureMonths + 
                         ", StartYear: " + startDate.getYear() + 
                         ", StartMonth: " + startDate.getMonthValue());
        EMILoan emiLoan = new EMILoan(
            principal,
            tenureMonths,
            startDate.getYear(),
            startDate.getMonthValue(),
            loan.getCompoundingFrequency() != null ? 
                convertCompoundingFrequency(loan.getCompoundingFrequency()) : 
                CompoundingFrequency.MONTHLY
        );
        
        // Set loan type based on rate phases or entity default
        boolean useFixedTenure = true; // Default to Fixed Tenure
        if (!ratePhases.isEmpty()) {
            // Use loan type from the latest rate phase
            RatePhaseEntityV2 latestPhase = ratePhases.get(ratePhases.size() - 1);
            if (latestPhase.getLoanType() != null) {
                useFixedTenure = (latestPhase.getLoanType() == com.lms.entity.RatePhaseEntityV2.LoanType.FIXED_TENURE);
            }
        } else if (loan.getLoanType() != null) {
            // Fallback to loan entity type
            useFixedTenure = (loan.getLoanType() == com.lms.entity.LoanEntityV2.LoanType.FIXED_TENURE);
        }
        
        if (useFixedTenure) {
            emiLoan.setOption(1); // Fixed Tenure
        } else {
            emiLoan.setOption(2); // Fixed EMI
        }
        
        // Convert rate phases from entities to model objects with proper rate mapping
        List<RatePhase> modelRatePhases = new ArrayList<>();
        
        // Sort rate phases by effective date
        ratePhases.sort((r1, r2) -> r1.getEffectiveFrom().compareTo(r2.getEffectiveFrom()));
        
        // Check if loan is fully disbursed (total actual disbursements = sanctioned amount)
        boolean isFullyDisbursed = false;
        double totalActualDisbursed = 0.0;
        boolean hasProgressiveDisbursements = false;
        
        if (disbursements != null && !disbursements.isEmpty()) {
            totalActualDisbursed = disbursements.stream()
                .filter(d -> d.getIsActual() != null && d.getIsActual())
                .mapToDouble(d -> d.getDisbursedAmount().doubleValue())
                .sum();
            isFullyDisbursed = Math.abs(totalActualDisbursed - principal) < 0.01;
            
            // Check for progressive disbursements (multiple actual disbursements on different dates)
            List<java.time.LocalDate> actualDisbursementDates = disbursements.stream()
                .filter(d -> d.getIsActual() != null && d.getIsActual())
                .map(DisbursementEntity::getDisbursementDate)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
            hasProgressiveDisbursements = actualDisbursementDates.size() > 1;
            
            logger.info("SCHEDULE DEBUG: Total actual disbursed: {}, Principal: {}, Fully disbursed: {}, Progressive: {}", 
                       totalActualDisbursed, principal, isFullyDisbursed, hasProgressiveDisbursements);
        }
        
        // Handle different disbursement scenarios
        if (hasProgressiveDisbursements) {
            // Progressive disbursements - create phases for each disbursement
            logger.info("SCHEDULE DEBUG: Creating progressive disbursement phases");
            
            // Sort disbursements by date
            disbursements.sort((d1, d2) -> d1.getDisbursementDate().compareTo(d2.getDisbursementDate()));
            
            // Get the rate to use for disbursement phases (from first rate phase or default)
            double disbursementRate = !ratePhases.isEmpty() ? ratePhases.get(0).getFinalRate().doubleValue() : 12.0;
            
            java.time.LocalDate currentPhaseDate = startDate;
            
            for (int i = 0; i < disbursements.size(); i++) {
                DisbursementEntity disbursement = disbursements.get(i);
                if (!disbursement.getIsActual()) continue; // Skip planned disbursements
                
                java.time.LocalDate disbursementDate = disbursement.getDisbursementDate();
                
                // Calculate months from current phase date to disbursement date
                int monthsToDisburse = (int) java.time.temporal.ChronoUnit.MONTHS.between(currentPhaseDate, disbursementDate);
                if (monthsToDisburse < 0) monthsToDisburse = 0;
                
                // If there are months before disbursement, create a pre-disbursement phase
                if (monthsToDisburse > 0 && i > 0) {
                    RatePhase prePhase = new RatePhase(
                        monthsToDisburse,
                        disbursementRate,
                        0, 0, 0.0, false, 0.0, false,
                        currentPhaseDate.getDayOfMonth(),
                        currentPhaseDate.getMonthValue(),
                        currentPhaseDate.getYear()
                    );
                    modelRatePhases.add(prePhase);
                    logger.info("SCHEDULE DEBUG: Added pre-disbursement phase: {} months", monthsToDisburse);
                }
                
                // Create disbursement phase
                RatePhase disbursementPhase = new RatePhase(
                    1, disbursementRate, 0, 0, 0.0, true,
                    disbursement.getDisbursedAmount().doubleValue(),
                    false,
                    disbursementDate.getDayOfMonth(),
                    disbursementDate.getMonthValue(),
                    disbursementDate.getYear()
                );
                modelRatePhases.add(disbursementPhase);
                logger.info("SCHEDULE DEBUG: Added disbursement phase: ₹{} on {}", 
                           disbursement.getDisbursedAmount(), disbursementDate);
                
                currentPhaseDate = disbursementDate.plusMonths(1);
            }
            
            // Add final phase for remaining tenure with rate changes
            java.time.LocalDate loanEndDate = startDate.plusMonths(tenureMonths);
            int remainingMonths = (int) java.time.temporal.ChronoUnit.MONTHS.between(currentPhaseDate, loanEndDate);
            if (remainingMonths > 0) {
                // Apply rate changes to the final phase if they exist
                if (!ratePhases.isEmpty()) {
                    // Find rate changes that occur after the last disbursement
                    final java.time.LocalDate finalCurrentPhaseDate = currentPhaseDate;
                    List<RatePhaseEntityV2> applicableRateChanges = ratePhases.stream()
                        .filter(rp -> rp.getEffectiveFrom().isAfter(finalCurrentPhaseDate) || rp.getEffectiveFrom().equals(finalCurrentPhaseDate))
                        .sorted((r1, r2) -> r1.getEffectiveFrom().compareTo(r2.getEffectiveFrom()))
                        .collect(java.util.stream.Collectors.toList());
                    
                    if (!applicableRateChanges.isEmpty()) {
                        // Create phases for each rate change
                        java.time.LocalDate phaseStartDate = currentPhaseDate;
                        
                        for (int i = 0; i < applicableRateChanges.size(); i++) {
                            RatePhaseEntityV2 rateChange = applicableRateChanges.get(i);
                            java.time.LocalDate rateEffectiveDate = rateChange.getEffectiveFrom();
                            
                            // Create phase before rate change if needed
                            if (rateEffectiveDate.isAfter(phaseStartDate)) {
                                int monthsBeforeRateChange = (int) java.time.temporal.ChronoUnit.MONTHS.between(phaseStartDate, rateEffectiveDate);
                                if (monthsBeforeRateChange > 0) {
                                    double preRateChangeRate = i == 0 ? 
                                        (!ratePhases.isEmpty() ? ratePhases.get(0).getFinalRate().doubleValue() : 12.0) :
                                        applicableRateChanges.get(i-1).getFinalRate().doubleValue();
                                    
                                    RatePhase preRatePhase = new RatePhase(
                                        monthsBeforeRateChange, preRateChangeRate, 0, 0, 0.0, false, 0.0, false,
                                        phaseStartDate.getDayOfMonth(),
                                        phaseStartDate.getMonthValue(),
                                        phaseStartDate.getYear()
                                    );
                                    modelRatePhases.add(preRatePhase);
                                    logger.info("SCHEDULE DEBUG: Added pre-rate-change phase: {} months at {}%", 
                                               monthsBeforeRateChange, preRateChangeRate);
                                }
                                phaseStartDate = rateEffectiveDate;
                            }
                            
                            // Calculate months for this rate phase
                            int ratePhaseMonths;
                            if (i < applicableRateChanges.size() - 1) {
                                java.time.LocalDate nextRateDate = applicableRateChanges.get(i + 1).getEffectiveFrom();
                                ratePhaseMonths = (int) java.time.temporal.ChronoUnit.MONTHS.between(phaseStartDate, nextRateDate);
                            } else {
                                ratePhaseMonths = (int) java.time.temporal.ChronoUnit.MONTHS.between(phaseStartDate, loanEndDate);
                            }
                            
                            if (ratePhaseMonths > 0) {
                                RatePhase ratePhase = new RatePhase(
                                    ratePhaseMonths,
                                    rateChange.getFinalRate().doubleValue(),
                                    rateChange.getMoratoriumMonths(),
                                    rateChange.getMoratoriumType(),
                                    rateChange.getPartialEmi().doubleValue(),
                                    false, 0.0,
                                    (i == applicableRateChanges.size() - 1), // Final phase
                                    phaseStartDate.getDayOfMonth(),
                                    phaseStartDate.getMonthValue(),
                                    phaseStartDate.getYear()
                                );
                                modelRatePhases.add(ratePhase);
                                logger.info("SCHEDULE DEBUG: Added rate change phase: {} months at {}%", 
                                           ratePhaseMonths, rateChange.getFinalRate());
                                phaseStartDate = phaseStartDate.plusMonths(ratePhaseMonths);
                            }
                        }
                    } else {
                        // No applicable rate changes, use default rate
                        double finalRate = ratePhases.get(ratePhases.size() - 1).getFinalRate().doubleValue();
                        RatePhase finalPhase = new RatePhase(
                            remainingMonths, finalRate, 0, 0, 0.0, false, 0.0, true,
                            currentPhaseDate.getDayOfMonth(),
                            currentPhaseDate.getMonthValue(),
                            currentPhaseDate.getYear()
                        );
                        modelRatePhases.add(finalPhase);
                        logger.info("SCHEDULE DEBUG: Added final phase: {} months at {}%", remainingMonths, finalRate);
                    }
                } else {
                    // No rate phases, use default
                    RatePhase finalPhase = new RatePhase(
                        remainingMonths, 12.0, 0, 0, 0.0, false, 0.0, true,
                        currentPhaseDate.getDayOfMonth(),
                        currentPhaseDate.getMonthValue(),
                        currentPhaseDate.getYear()
                    );
                    modelRatePhases.add(finalPhase);
                    logger.info("SCHEDULE DEBUG: Added final default phase: {} months at 12%", remainingMonths);
                }
            }
        } else if (isFullyDisbursed) {
            // Fully disbursed on single date - create rate-based phases without principal duplication
            logger.info("SCHEDULE DEBUG: Loan is fully disbursed on single date, creating rate-based phases");
            
            if (!ratePhases.isEmpty()) {
                java.time.LocalDate currentDate = startDate;
                
                // Create initial phase if first rate change doesn't start from loan start
                RatePhaseEntityV2 firstRateChange = ratePhases.get(0);
                if (!firstRateChange.getEffectiveFrom().equals(startDate)) {
                    int initialPhaseMonths = (int) java.time.temporal.ChronoUnit.MONTHS.between(startDate, firstRateChange.getEffectiveFrom());
                    if (initialPhaseMonths > 0) {
                        double initialRate = 10.5;
                        RatePhase initialPhase = new RatePhase(
                            initialPhaseMonths, initialRate, 0, 0, 0.0, true,
                            principal, // Principal only for first phase
                            false,
                            startDate.getDayOfMonth(),
                            startDate.getMonthValue(),
                            startDate.getYear()
                        );
                        modelRatePhases.add(initialPhase);
                        logger.info("SCHEDULE DEBUG: Added initial phase: {} months at {}%", initialPhaseMonths, initialRate);
                        currentDate = firstRateChange.getEffectiveFrom();
                    }
                }
                
                // Process rate change phases
                for (int i = 0; i < ratePhases.size(); i++) {
                    RatePhaseEntityV2 currentPhase = ratePhases.get(i);
                    java.time.LocalDate phaseStartDate = currentPhase.getEffectiveFrom();
                    
                    int phaseMonths;
                    if (i < ratePhases.size() - 1) {
                        java.time.LocalDate nextRateDate = ratePhases.get(i + 1).getEffectiveFrom();
                        phaseMonths = (int) java.time.temporal.ChronoUnit.MONTHS.between(phaseStartDate, nextRateDate);
                        if (phaseMonths <= 0) phaseMonths = 1;
                    } else {
                        java.time.LocalDate loanEndDate = startDate.plusMonths(tenureMonths);
                        phaseMonths = (int) java.time.temporal.ChronoUnit.MONTHS.between(phaseStartDate, loanEndDate);
                        if (phaseMonths <= 0) phaseMonths = 1;
                    }
                    
                    RatePhase phase = new RatePhase(
                        phaseMonths,
                        currentPhase.getFinalRate().doubleValue(),
                        currentPhase.getMoratoriumMonths(),
                        currentPhase.getMoratoriumType(),
                        currentPhase.getPartialEmi().doubleValue(),
                        true,
                        (i == 0 && modelRatePhases.isEmpty()) ? principal : 0, // Principal only for first phase
                        (i == ratePhases.size() - 1),
                        phaseStartDate.getDayOfMonth(),
                        phaseStartDate.getMonthValue(),
                        phaseStartDate.getYear()
                    );
                    modelRatePhases.add(phase);
                    logger.info("SCHEDULE DEBUG: Added rate phase {}: {} months at {}%", 
                               i+1, phaseMonths, currentPhase.getFinalRate());
                }
            } else {
                // No rate phases - create single default phase
                RatePhase singlePhase = new RatePhase(
                    tenureMonths, 12.0, 0, 0, 0.0, true, principal, true,
                    startDate.getDayOfMonth(),
                    startDate.getMonthValue(),
                    startDate.getYear()
                );
                modelRatePhases.add(singlePhase);
                logger.info("SCHEDULE DEBUG: Added single default phase: ₹{}, {} months at 12%", 
                           principal, tenureMonths);
            }
        }
        
        // Handle rate phases for non-disbursement scenarios or when no disbursements exist
        if (!hasProgressiveDisbursements && !isFullyDisbursed) {
            if (!ratePhases.isEmpty()) {
                System.out.println("DEBUG: Converting " + ratePhases.size() + " rate phases with proper timing");
                
                java.time.LocalDate currentDate = startDate;
                
                // Check if we need to create an initial rate phase
                RatePhaseEntityV2 firstRateChange = ratePhases.get(0);
                if (!firstRateChange.getEffectiveFrom().equals(startDate)) {
                    int initialPhaseMonths = (int) java.time.temporal.ChronoUnit.MONTHS.between(startDate, firstRateChange.getEffectiveFrom());
                    if (initialPhaseMonths > 0) {
                        double initialRate = 10.5;
                        System.out.println("DEBUG: Creating initial rate phase - Rate: " + initialRate + 
                                         "%, Months: " + initialPhaseMonths + ", From: " + startDate);
                        
                        RatePhase initialPhase = new RatePhase(
                            initialPhaseMonths, initialRate, 0, 0, 0.0, true,
                            principal, false,
                            startDate.getDayOfMonth(),
                            startDate.getMonthValue(),
                            startDate.getYear()
                        );
                        modelRatePhases.add(initialPhase);
                        currentDate = firstRateChange.getEffectiveFrom();
                    }
                }
                
                // Process rate change phases
                for (int i = 0; i < ratePhases.size(); i++) {
                    RatePhaseEntityV2 currentPhase = ratePhases.get(i);
                    java.time.LocalDate phaseStartDate = currentPhase.getEffectiveFrom();
                    
                    int phaseMonths;
                    if (i < ratePhases.size() - 1) {
                        java.time.LocalDate nextRateDate = ratePhases.get(i + 1).getEffectiveFrom();
                        phaseMonths = (int) java.time.temporal.ChronoUnit.MONTHS.between(phaseStartDate, nextRateDate);
                        if (phaseMonths <= 0) phaseMonths = 1;
                    } else {
                        java.time.LocalDate loanEndDate = startDate.plusMonths(tenureMonths);
                        phaseMonths = (int) java.time.temporal.ChronoUnit.MONTHS.between(phaseStartDate, loanEndDate);
                        if (phaseMonths <= 0) phaseMonths = 1;
                    }
                    
                    System.out.println("DEBUG: Rate Change Phase " + (i+1) + " - Rate: " + currentPhase.getFinalRate() + 
                                     "%, Months: " + phaseMonths + ", From: " + phaseStartDate);
                    
                    RatePhase phase = new RatePhase(
                        phaseMonths,
                        currentPhase.getFinalRate().doubleValue(),
                        currentPhase.getMoratoriumMonths(),
                        currentPhase.getMoratoriumType(),
                        currentPhase.getPartialEmi().doubleValue(),
                        true,
                        (i == 0 && modelRatePhases.isEmpty()) ? principal : 0, // Principal only for first phase
                        (i == ratePhases.size() - 1),
                        phaseStartDate.getDayOfMonth(),
                        phaseStartDate.getMonthValue(),
                        phaseStartDate.getYear()
                    );
                    modelRatePhases.add(phase);
                }
            } else if (modelRatePhases.isEmpty()) {
                // No rate phases and no disbursement phases - create default phase
                System.out.println("DEBUG: No rate phases found, creating default phase");
                RatePhase defaultPhase = new RatePhase(
                    tenureMonths, 10.0, 0, 0, 0.0, true, principal, true,
                    startDate.getDayOfMonth(),
                    startDate.getMonthValue(),
                    startDate.getYear()
                );
                modelRatePhases.add(defaultPhase);
            }
        }
        
        // Set rate phases using addPhase method
        for (RatePhase phase : modelRatePhases) {
            emiLoan.addPhase(phase);
        }
        
        return emiLoan;
    }
    
    /**
     * Find the applicable rate phase for a given date
     */
    private RatePhaseEntityV2 findApplicableRatePhase(List<RatePhaseEntityV2> ratePhases, java.time.LocalDate targetDate) {
        // Find the rate phase that is effective for the target date
        RatePhaseEntityV2 applicablePhase = ratePhases.get(0); // Default to first phase
        
        for (RatePhaseEntityV2 phase : ratePhases) {
            if (!phase.getEffectiveFrom().isAfter(targetDate)) {
                applicablePhase = phase; // This phase is effective
            } else {
                break; // Future phases don't apply
            }
        }
        
        return applicablePhase;
    }
    
    /**
     * Convert entity compounding frequency to model enum
     */
    private CompoundingFrequency convertCompoundingFrequency(com.lms.entity.LoanEntityV2.CompoundingFrequency entityFreq) {
        if (entityFreq == com.lms.entity.LoanEntityV2.CompoundingFrequency.MONTHLY) {
            return CompoundingFrequency.MONTHLY;
        } else if (entityFreq == com.lms.entity.LoanEntityV2.CompoundingFrequency.QUARTERLY) {
            return CompoundingFrequency.QUARTERLY;
        } else if (entityFreq == com.lms.entity.LoanEntityV2.CompoundingFrequency.DAILY) {
            return CompoundingFrequency.DAILY;
        } else if (entityFreq == com.lms.entity.LoanEntityV2.CompoundingFrequency.ANNUALLY) {
            return CompoundingFrequency.ANNUALLY;
        } else {
            return CompoundingFrequency.MONTHLY;
        }
    }
    
    /**
     * Recalculate loan after changes (disbursement, rate change, etc.)
     */
    public void recalculateLoan(String loanId) {
        // This would trigger recalculation and update derived fields
        // Implementation depends on business requirements
        LoanCalculationResponse calculation = calculateLoan(loanId);
        
        // Update loan entity with new calculations
        Optional<LoanEntityV2> loanOpt = loanRepository.findById(loanId);
        if (loanOpt.isPresent()) {
            LoanEntityV2 loan = loanOpt.get();
            LoanSummaryResponse summary = calculation.getSummary();
            loanRepository.save(loan);
        }
    }
}

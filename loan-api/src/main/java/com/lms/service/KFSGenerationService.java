package com.lms.service;

import com.lms.dto.KeyFactSheetResponse;
import com.lms.entity.*;
import com.lms.repository.LoanRepositoryV2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class KFSGenerationService {
    
    @Autowired
    private LoanRepositoryV2 loanRepository;
    
    @Autowired
    private LoanCalculationService loanCalculationService;
    
    public Object generateKFS(String loanId) {
        // Get loan with all related data
        Optional<LoanEntityV2> loanOpt = loanRepository.findById(loanId);
        if (!loanOpt.isPresent()) {
            throw new RuntimeException("Loan not found: " + loanId);
        }
        
        LoanEntityV2 loan = loanOpt.get();
        
        // Create a simple map-based response for now
        java.util.Map<String, Object> kfs = new java.util.HashMap<>();
        
        // Basic loan information
        kfs.put("loanId", loan.getLoanId());
        kfs.put("customerId", loan.getCustomer().getCustomerId());
        kfs.put("customerName", loan.getCustomer().getName());
        kfs.put("sanctionAmount", loan.getSanctionAmount());
        kfs.put("sanctionedDate", formatDate(loan.getSanctionedDate()));
        kfs.put("tenureMonths", loan.getTenureMonths());
        kfs.put("loanType", loan.getLoanType().toString());
        kfs.put("status", loan.getStatus().toString());
        kfs.put("maturityDate", formatDate(loan.getMaturityDate()));
        
        // Rate phases
        Set<RatePhaseEntityV2> ratePhases = loan.getRatePhases();
        kfs.put("ratePhases", ratePhases.stream().map(rp -> {
            Map<String,Object> phase = new HashMap<>();
            phase.put("effectiveFrom", formatDate(rp.getEffectiveFrom()));
            phase.put("effectiveTo", formatDate(rp.getEffectiveTo()));
            phase.put("finalRate", rp.getFinalRate());
            phase.put("benchmark", rp.getBenchmark());
            phase.put("benchmarkRate", rp.getBenchmarkRate());
            phase.put("spread", rp.getSpread());
            phase.put("isActive", rp.getIsActive());
            return phase;
        }).collect(Collectors.toList()));
        
        // Disbursements - separate planned and actual
        Set<DisbursementEntity> disbursements = loan.getDisbursements();
        
        // Planned disbursements (from loan calculation)
        List<Map<String,Object>> plannedDisbursements = disbursements.stream()
            .filter(d -> !d.getIsActual())
            .map(d -> {
                Map<String,Object> disb = new java.util.HashMap<>();
                disb.put("disbursementId", d.getDisbursementId());
                disb.put("amount", d.getDisbursedAmount());
                disb.put("disbursementDate", formatDate(d.getDisbursementDate()));
                disb.put("mode", d.getMode().toString());
                disb.put("type", "PLANNED");
                return disb;
            }).collect(Collectors.toList());
        
        // Actual disbursements (manually added)
        List<Map<String,Object>> actualDisbursements = disbursements.stream()
            .filter(d -> d.getIsActual())
            .map(d -> {
                Map<String,Object> disb = new java.util.HashMap<>();
                disb.put("disbursementId", d.getDisbursementId());
                disb.put("amount", d.getDisbursedAmount());
                disb.put("disbursementDate", formatDate(d.getDisbursementDate()));
                disb.put("mode", d.getMode().toString());
                disb.put("type", "ACTUAL");
                disb.put("cumulativeBalance", d.getCumulativeBalance());
                return disb;
            }).collect(Collectors.toList());
        
        kfs.put("plannedDisbursements", plannedDisbursements);
        kfs.put("actualDisbursements", actualDisbursements);
        kfs.put("disbursements", actualDisbursements); // Keep for backward compatibility
        
        // Calculate disbursement totals
        BigDecimal totalPlannedAmount = plannedDisbursements.stream()
            .map(d -> new BigDecimal(d.get("amount").toString()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalActualAmount = actualDisbursements.stream()
            .map(d -> new BigDecimal(d.get("amount").toString()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        kfs.put("totalPlannedDisbursement", totalPlannedAmount);
        kfs.put("totalActualDisbursement", totalActualAmount);
        kfs.put("pendingDisbursement", loan.getSanctionAmount().subtract(totalActualAmount));
        kfs.put("disbursedAmount", totalActualAmount);
        kfs.put("outstandingPrincipal", totalActualAmount); // Simplified for now
        
        // Charges
        Set<LoanChargeEntity> charges = loan.getCharges();
        kfs.put("charges", charges.stream().map(c -> {
            Map<String,Object> charge = new java.util.HashMap<>();
            charge.put("chargeType", c.getChargeType().toString());
            charge.put("amount", c.getAmount());
            charge.put("paidAmount", c.getPaidAmount());
            charge.put("outstandingAmount", c.getOutstandingAmount());
            charge.put("appliedOnDate", formatDate(c.getAppliedOnDate()));
            return charge;
        }).collect(Collectors.toList()));
        
        // Charges summary
        if (charges != null && !charges.isEmpty()) {
            BigDecimal totalCharges = charges.stream()
                .map(c -> c.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal outstandingCharges = charges.stream()
                .map(c -> c.getOutstandingAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            kfs.put("totalCharges", totalCharges);
            kfs.put("outstandingCharges", outstandingCharges);
        }
        
        // Rate change history with detailed information
        Set<RatePhaseEntityV2> rateHistory = loan.getRatePhases();
        if (rateHistory != null && !rateHistory.isEmpty()) {
            List<Map<String,Object>> rateChanges = rateHistory.stream()
                .map(rp -> {
                    Map<String,Object> change = new HashMap<>();
                    change.put("effectiveDate", formatDate(rp.getEffectiveFrom()));
                    change.put("endDate", formatDate(rp.getEffectiveTo()));
                    change.put("finalRate", rp.getFinalRate());
                    change.put("benchmark", rp.getBenchmark());
                    change.put("benchmarkRate", rp.getBenchmarkRate());
                    change.put("spread", rp.getSpread());
                    change.put("isActive", rp.getIsActive());
                    change.put("createdDate", rp.getCreatedAt() != null ? rp.getCreatedAt().toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : null);
                    return change;
                }).collect(Collectors.toList());
            
            kfs.put("rateChangeHistory", rateChanges);
            kfs.put("rateChangeCount", rateHistory.size());
        }
        
        // Financial calculations
        kfs.put("currentEMI", calculateCurrentEMI(loan));
        kfs.put("totalInterest", calculateTotalInterest(loan));
        kfs.put("totalCost", calculateTotalCost(loan));
        
        return kfs;
    }
    
    private RatePhaseEntityV2 getCurrentRatePhase(LoanEntityV2 loan) {
        return loan.getRatePhases().stream()
            .filter(RatePhaseEntityV2::getIsActive)
            .findFirst()
            .orElse(null);
    }
    
    private BigDecimal calculateCurrentEMI(LoanEntityV2 loan) {
        // Use the loan calculation service to get the actual EMI from the progressive disbursement schedule
        try {
            List<com.lms.dto.AmortizationEntryResponse> schedule = loanCalculationService.generateAmortizationSchedule(loan.getLoanId());
            
            // Find the current/final EMI amount from the schedule (after all disbursements)
            BigDecimal currentEMI = BigDecimal.ZERO;
            for (com.lms.dto.AmortizationEntryResponse entry : schedule) {
                if (entry.getEmiPayment() != null && entry.getEmiPayment() > 0) {
                    currentEMI = BigDecimal.valueOf(entry.getEmiPayment());
                    // Continue to get the final EMI amount (after all disbursements)
                }
            }
            
            if (currentEMI.compareTo(BigDecimal.ZERO) > 0) {
                return currentEMI;
            }
        } catch (Exception e) {
            // Fallback to old calculation if schedule generation fails
            System.err.println("Failed to get EMI from schedule, using fallback calculation: " + e.getMessage());
        }
        
        // Fallback calculation using disbursed amount
        RatePhaseEntityV2 currentRate = getCurrentRatePhase(loan);
        BigDecimal rate = (currentRate != null) ? currentRate.getFinalRate() : new BigDecimal("12.0");
        
        // Calculate actual disbursed amount
        BigDecimal principal;
        Set<DisbursementEntity> disbursements = loan.getDisbursements();
        if (disbursements != null && !disbursements.isEmpty()) {
            principal = disbursements.stream()
                .map(DisbursementEntity::getDisbursedAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else {
            principal = loan.getSanctionAmount();
        }
        
        BigDecimal monthlyRate = rate.divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        int tenure = loan.getTenureMonths();
        
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(tenure), 2, RoundingMode.HALF_UP);
        }
        
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal onePlusRPowerN = onePlusR.pow(tenure);
        
        BigDecimal numerator = principal.multiply(monthlyRate).multiply(onePlusRPowerN);
        BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE);
        
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calculateTotalInterest(LoanEntityV2 loan) {
        // Use the loan calculation service to get the actual total interest from the progressive disbursement schedule
        try {
            List<com.lms.dto.AmortizationEntryResponse> schedule = loanCalculationService.generateAmortizationSchedule(loan.getLoanId());
            
            // Sum up all interest payments from the schedule
            BigDecimal totalInterest = BigDecimal.ZERO;
            for (com.lms.dto.AmortizationEntryResponse entry : schedule) {
                if (entry.getInterest() != null && entry.getInterest() > 0) {
                    totalInterest = totalInterest.add(BigDecimal.valueOf(entry.getInterest()));
                }
            }
            
            if (totalInterest.compareTo(BigDecimal.ZERO) > 0) {
                return totalInterest;
            }
        } catch (Exception e) {
            // Fallback to old calculation if schedule generation fails
            System.err.println("Failed to get total interest from schedule, using fallback calculation: " + e.getMessage());
        }
        
        // Fallback calculation using disbursed amount
        BigDecimal currentEMI = calculateCurrentEMI(loan);
        BigDecimal totalPayments = currentEMI.multiply(BigDecimal.valueOf(loan.getTenureMonths()));
        
        // Use actual disbursed amount instead of sanction amount
        BigDecimal principal;
        Set<DisbursementEntity> disbursements = loan.getDisbursements();
        if (disbursements != null && !disbursements.isEmpty()) {
            principal = disbursements.stream()
                .map(DisbursementEntity::getDisbursedAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else {
            principal = loan.getSanctionAmount();
        }
        
        return totalPayments.subtract(principal);
    }
    
    private BigDecimal calculateTotalCost(LoanEntityV2 loan) {
        return loan.getSanctionAmount().add(calculateTotalInterest(loan));
    }
    
    private String formatDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
    
    private BigDecimal getChargeAmountByType(List<LoanChargeEntity> charges, LoanChargeEntity.ChargeType type) {
        return charges.stream()
            .filter(charge -> charge.getChargeType() == type)
            .map(LoanChargeEntity::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
}

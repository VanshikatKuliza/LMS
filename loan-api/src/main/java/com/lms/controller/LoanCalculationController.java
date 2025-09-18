package com.lms.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.lms.entity.*;
import com.lms.repository.*;
import com.lms.service.KFSService;
import com.lms.entity.KFSTriggerEvent;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class LoanCalculationController {
    
    @Autowired
    private LoanRepositoryV2 loanRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private RatePhaseRepositoryV2 ratePhaseRepository;
    
    @Autowired
    private DisbursementRepository disbursementRepository;
    
    @Autowired
    private KFSService kfsService;
    
    // @Autowired
    // private CalcLoanMappingService calcLoanMappingService;
    
    @PostMapping("/loan/calculate")
    public ResponseEntity<?> calculateLoan(@RequestBody Map<String, Object> loanRequest) {
        try {
            // Extract basic loan parameters with debugging
            Object principalObj = loanRequest.get("principal");
            Object tenureObj = loanRequest.get("tenureMonths");
            if (tenureObj == null) {
                tenureObj = loanRequest.get("tenure"); // Fallback for backward compatibility
            }
            
            // Debug logging
            System.out.println("DEBUG: principalObj = " + principalObj + " (type: " + (principalObj != null ? principalObj.getClass().getSimpleName() : "null") + ")");
            System.out.println("DEBUG: tenureObj = " + tenureObj + " (type: " + (tenureObj != null ? tenureObj.getClass().getSimpleName() : "null") + ")");
            System.out.println("DEBUG: Full request = " + loanRequest);
            
            double principal = 0;
            int tenure = 0;
            
            if (principalObj instanceof Number) {
                principal = ((Number) principalObj).doubleValue();
            } else if (principalObj instanceof String) {
                try {
                    principal = Double.parseDouble((String) principalObj);
                } catch (NumberFormatException e) {
                    // Keep as 0
                }
            }
            
            if (tenureObj instanceof Number) {
                tenure = ((Number) tenureObj).intValue();
            } else if (tenureObj instanceof String) {
                try {
                    tenure = Integer.parseInt((String) tenureObj);
                } catch (NumberFormatException e) {
                    // Keep as 0
                }
            }
            
            System.out.println("DEBUG: Parsed principal = " + principal + ", tenure = " + tenure);
            
            // Input validation
            if (principal <= 0) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Principal amount must be greater than 0");
                errorResponse.put("errorCode", "INVALID_PRINCIPAL");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            if (tenure <= 0) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Tenure must be greater than 0 months");
                errorResponse.put("errorCode", "INVALID_TENURE");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            if (principal > 100000000) { // 10 crore limit
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Principal amount exceeds maximum limit of 10 crores");
                errorResponse.put("errorCode", "PRINCIPAL_LIMIT_EXCEEDED");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            if (tenure > 600) { // 50 years limit
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Tenure exceeds maximum limit of 600 months");
                errorResponse.put("errorCode", "TENURE_LIMIT_EXCEEDED");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            // Generate a unique loan ID
            String loanId = "CALC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            // Extract customer ID from request
            String customerId = (String) loanRequest.get("customerId");
            
            // Basic EMI calculation (simple approximation)
            double monthlyRate = 0.09 / 12; // Default 9% annual rate
            double emi = principal * monthlyRate * Math.pow(1 + monthlyRate, tenure) / 
                        (Math.pow(1 + monthlyRate, tenure) - 1);
            
            // Save loan to database
            try {
                saveLoanToDatabase(loanId, customerId, principal, tenure, loanRequest, emi);
                System.out.println("LOAN PERSISTED: ID=" + loanId + ", Customer=" + customerId + ", Principal=" + principal + ", EMI=" + emi);
            } catch (Exception dbError) {
                System.err.println("Failed to persist loan to database: " + dbError.getMessage());
                // Continue with response even if DB save fails for now
            }
            
            // Create response
            Map<String, Object> response = new HashMap<>();
            response.put("loanId", loanId);
            response.put("success", true);
            response.put("message", "Loan calculated successfully");
            
            Map<String, Object> summary = new HashMap<>();
            summary.put("principal", principal);
            summary.put("tenure", tenure);
            summary.put("monthlyEMI", Math.round(emi * 100.0) / 100.0);
            summary.put("totalAmount", Math.round(emi * tenure * 100.0) / 100.0);
            summary.put("totalInterest", Math.round((emi * tenure - principal) * 100.0) / 100.0);
            
            response.put("summary", summary);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error calculating loan: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @Transactional
    private void saveLoanToDatabase(String calcLoanId, String customerId, double principal, int tenure, Map<String, Object> loanRequest, double emi) {
        try {
            // Find customer by customer_id string
            CustomerEntity customer = null;
            if (customerId != null && !customerId.trim().isEmpty()) {
                customer = customerRepository.findById(customerId).orElse(null);
            }
            
            if (customer == null) {
                System.out.println("Customer not found: " + customerId + ", creating loan without customer association");
                // Create loan without customer for calculation purposes
            }
            
            // Extract start date from request
            int startYear = ((Number) loanRequest.getOrDefault("startYear", 2025)).intValue();
            int startMonth = ((Number) loanRequest.getOrDefault("startMonth", 1)).intValue();
            int startDay = ((Number) loanRequest.getOrDefault("startDay", 1)).intValue();
            
            // Create loan entity with proper database schema
            LoanEntityV2 loan = new LoanEntityV2();
            loan.setLoanId(calcLoanId); // Store CALC-* ID directly as loanId
            loan.setCustomer(customer);
            loan.setSanctionAmount(BigDecimal.valueOf(principal));
            loan.setSanctionedDate(LocalDate.of(startYear, startMonth, startDay));
            loan.setTenureMonths(tenure);
            loan.setLoanType(LoanEntityV2.LoanType.FIXED_TENURE);
            loan.setCompoundingFrequency(LoanEntityV2.CompoundingFrequency.MONTHLY);
            loan.setStatus(LoanEntityV2.LoanStatus.ACTIVE);
            loan.setCreatedAt(LocalDateTime.now());
            loan.setCreatedBy("SYSTEM_CALCULATION");
            
            // Save loan - database will auto-generate UUID for loan_id
            loan = loanRepository.save(loan);
            
            // Since we're storing CALC-* ID directly as loanId, no mapping needed
            // calcLoanMappingService.createMapping(calcLoanId, loan.getLoanId());
            
            System.out.println("LOAN SAVED: CALC-ID=" + calcLoanId + ", DB-UUID=" + loan.getLoanId() + ", Customer=" + customerId);
            
            // Save rate phases from request
            List<Map<String, Object>> ratePhases = (List<Map<String, Object>>) loanRequest.get("ratePhases");
            if (ratePhases != null && !ratePhases.isEmpty()) {
                for (Map<String, Object> phaseData : ratePhases) {
                    RatePhaseEntityV2 ratePhase = new RatePhaseEntityV2();
                    ratePhase.setLoan(loan);
                    // Use loan start date instead of current date
                    ratePhase.setEffectiveFrom(LocalDate.of(startYear, startMonth, startDay));
                    ratePhase.setBenchmark("FIXED");
                    ratePhase.setBenchmarkRate(BigDecimal.ZERO);
                    
                    Object annualRateObj = phaseData.get("annualRate");
                    double annualRate = 9.0; // default
                    if (annualRateObj instanceof Number) {
                        annualRate = ((Number) annualRateObj).doubleValue();
                    }
                    
                    // Extract moratorium data from phase
                    Object moratoriumMonthsObj = phaseData.get("moratoriumMonths");
                    int moratoriumMonths = 0;
                    if (moratoriumMonthsObj instanceof Number) {
                        moratoriumMonths = ((Number) moratoriumMonthsObj).intValue();
                    }
                    
                    Object moratoriumTypeObj = phaseData.get("moratoriumType");
                    int moratoriumType = 0;
                    if (moratoriumTypeObj instanceof Number) {
                        moratoriumType = ((Number) moratoriumTypeObj).intValue();
                    }
                    
                    Object partialEMIObj = phaseData.get("partialEMI");
                    double partialEMI = 0.0;
                    if (partialEMIObj instanceof Number) {
                        partialEMI = ((Number) partialEMIObj).doubleValue();
                    }
                    
                    ratePhase.setSpread(BigDecimal.valueOf(annualRate));
                    ratePhase.setFinalRate(BigDecimal.valueOf(annualRate));
                    ratePhase.setMoratoriumMonths(moratoriumMonths);
                    ratePhase.setMoratoriumType(moratoriumType);
                    ratePhase.setPartialEmi(BigDecimal.valueOf(partialEMI));
                    ratePhase.setIsActive(true);
                    ratePhase.setCreatedAt(LocalDateTime.now());
                    ratePhase.setCreatedBy("SYSTEM_CALCULATION");
                    
                    ratePhaseRepository.save(ratePhase);
                }
            }
            
            // Save PLANNED disbursement schedule from request (not actual disbursements)
            List<Map<String, Object>> disbursalSchedule = (List<Map<String, Object>>) loanRequest.get("disbursalSchedule");
            if (disbursalSchedule != null && !disbursalSchedule.isEmpty()) {
                for (Map<String, Object> disbursalData : disbursalSchedule) {
                    DisbursementEntity plannedDisbursement = new DisbursementEntity();
                    plannedDisbursement.setLoan(loan);
                    
                    Object amountObj = disbursalData.get("amount");
                    double amount = principal; // default to full principal
                    if (amountObj instanceof Number) {
                        amount = ((Number) amountObj).doubleValue();
                    }
                    
                    // Extract disbursement date from request
                    int disbursalYear = ((Number) disbursalData.getOrDefault("disbursalYear", startYear)).intValue();
                    int disbursalMonth = ((Number) disbursalData.getOrDefault("disbursalMonth", startMonth)).intValue();
                    int disbursalDay = ((Number) disbursalData.getOrDefault("disbursalDay", startDay)).intValue();
                    
                    plannedDisbursement.setDisbursedAmount(BigDecimal.valueOf(amount));
                    plannedDisbursement.setDisbursementDate(LocalDate.of(disbursalYear, disbursalMonth, disbursalDay));
                    plannedDisbursement.setMode(DisbursementEntity.DisbursementMode.NEFT);
                    plannedDisbursement.setRemarks("Planned disbursement from loan calculation");
                    plannedDisbursement.setIsActual(false); // Mark as PLANNED, not actual
                    plannedDisbursement.setCreatedAt(LocalDateTime.now());
                    plannedDisbursement.setCreatedBy("SYSTEM_CALCULATION");
                    
                    disbursementRepository.save(plannedDisbursement);
                }
            }
            
            // Auto-generate initial KFS for loan sanction
            try {
                kfsService.autoGenerateKFS(calcLoanId, KFSTriggerEvent.INITIAL_SANCTION, "SYSTEM_CALCULATION");
                System.out.println("Initial KFS generated for loan: " + calcLoanId);
            } catch (Exception e) {
                // Log error but don't fail loan creation
                System.err.println("Failed to generate initial KFS for loan " + calcLoanId + ": " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.err.println("Error saving loan to database: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    // Schedule endpoint removed - use CustomerLoanController.getAmortizationSchedule() instead
    
    @GetMapping("/loan/{loanId}/summary")
    public ResponseEntity<?> getLoanSummary(@PathVariable String loanId) {
        try {
            // Check if loan ID exists (basic validation)
            if (loanId == null || loanId.trim().isEmpty() || !loanId.startsWith("CALC-")) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Invalid loan ID");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            // Mock loan data - in real implementation, fetch from database
            Map<String, Object> summary = new HashMap<>();
            summary.put("loanId", loanId);
            summary.put("status", "ACTIVE");
            summary.put("message", "Loan summary retrieved");
            summary.put("principal", 500000.0);
            summary.put("tenure", 60);
            summary.put("monthlyEMI", 10607.02);
            summary.put("totalAmount", 636421.2);
            summary.put("totalInterest", 136421.2);
            summary.put("interestRate", 9.0);
            
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving loan summary: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @GetMapping("/loan/health")
    public ResponseEntity<?> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Loan Calculation Service");
        health.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(health);
    }
}

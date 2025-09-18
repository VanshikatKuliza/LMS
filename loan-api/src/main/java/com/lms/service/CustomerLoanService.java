package com.lms.service;

import com.lms.dto.*;
import com.lms.entity.*;
import com.lms.repository.*;
import com.lms.entity.KFSTriggerEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class CustomerLoanService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private LoanRepositoryV2 loanRepository;
    
    @Autowired
    private DisbursementRepository disbursementRepository;
    
    @Autowired
    private RatePhaseRepositoryV2 ratePhaseRepository;
    
    @Autowired
    private LoanChargeRepository loanChargeRepository;
    
    @Autowired
    private LoanEventHistoryRepository eventHistoryRepository;
    
    @Autowired
    private KFSService kfsService;
    
    // @Autowired
    // private CalcLoanMappingService calcLoanMappingService;
    
    // Customer Management
    public CustomerEntity createCustomer(CustomerRequest request) {
        // Check if customer already exists
        if (customerRepository.existsById(request.getCustomerId())) {
            throw new RuntimeException("Customer with ID " + request.getCustomerId() + " already exists");
        }
        
        CustomerEntity customer = new CustomerEntity();
        customer.setCustomerId(request.getCustomerId());
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setPanNumber(request.getPanNumber());
        customer.setAadharNumber(request.getAadharNumber());
        customer.setCreatedBy(request.getCreatedBy());
        customer.setCreatedAt(LocalDateTime.now());
        customer.setUpdatedAt(LocalDateTime.now());
        
        return customerRepository.save(customer);
    }
    
    public List<CustomerEntity> searchCustomers(String searchTerm) {
        return customerRepository.searchCustomers(searchTerm);
    }
    
    public Optional<CustomerEntity> getCustomerById(String customerId) {
        return customerRepository.findById(customerId);
    }
    
    // Loan Management
    public LoanEntityV2 createLoan(LoanRequestV2 request) {
        // Validate customer exists
        CustomerEntity customer = customerRepository.findById(request.getCustomerId())
            .orElseThrow(() -> new RuntimeException("Customer not found: " + request.getCustomerId()));
        
        // Generate loan ID
        String loanId = generateNextLoanId();
        
        // Create loan entity
        LoanEntityV2 loan = new LoanEntityV2(
            loanId, customer, request.getSanctionAmount(), 
            request.getSanctionedDate(), request.getTenureMonths(), request.getLoanType()
        );
        loan.setCompoundingFrequency(request.getCompoundingFrequency());
        loan.setCreatedBy(request.getCreatedBy());
        
        // Save loan (triggers will create audit log)
        loan = loanRepository.save(loan);
        
        // Create initial rate phase
        RatePhaseEntityV2 initialRate = new RatePhaseEntityV2(
            loan, request.getSanctionedDate(), request.getBenchmark(),
            request.getBenchmarkRate(), request.getSpread(), request.getInitialRate()
        );
        initialRate.setCreatedBy(request.getCreatedBy());
        
        return loan;
    }
    
    public List<LoanEntityV2> getCustomerLoans(String customerId) {
        return loanRepository.findByCustomerCustomerId(customerId);
    }
    
    public List<LoanEntityV2> getActiveLoansForCustomer(String customerId) {
        return loanRepository.findActiveLoansForCustomer(customerId);
    }
    
    // Customer-centric workflow: resolve customer_id to loan_id
    public String resolveCustomerToLoan(String customerId) {
        List<LoanEntityV2> activeLoans = getActiveLoansForCustomer(customerId);
        
        if (activeLoans.isEmpty()) {
            throw new RuntimeException("No active loans found for customer: " + customerId);
        } else if (activeLoans.size() == 1) {
            return activeLoans.get(0).getLoanId();
        } else {
            // Multiple active loans - return list for user selection
            StringBuilder message = new StringBuilder("Multiple active loans found for customer " + customerId + ": ");
            activeLoans.forEach(loan -> message.append(loan.getLoanId()).append(", "));
            throw new RuntimeException(message.toString());
        }
    }
    
    // Disbursement Management
    public DisbursementEntity addDisbursement(String loanId, DisbursementRequest request) {
        // Find the loan (CALC-* loans are stored directly with their CALC-* ID)
        Optional<LoanEntityV2> loanOpt = loanRepository.findById(loanId);
        if (!loanOpt.isPresent()) {
            throw new RuntimeException("Loan not found: " + loanId);
        }
        LoanEntityV2 loan = loanOpt.get();
        
        // Validate disbursement amount doesn't exceed sanction
        BigDecimal totalDisbursed = loan.getTotalDisbursed().add(request.getDisbursedAmount());
        if (totalDisbursed.compareTo(loan.getSanctionAmount()) > 0) {
            throw new RuntimeException("Disbursement amount exceeds remaining sanction amount");
        }
        
        // Calculate cumulative balance (only from ACTUAL disbursements)
        BigDecimal previousTotal = disbursementRepository.getTotalActualDisbursedAmount(loanId);
        BigDecimal cumulativeBalance = previousTotal.add(request.getDisbursedAmount());
        
        DisbursementEntity disbursement = new DisbursementEntity(
            loan, request.getDisbursedAmount(), request.getDisbursementDate(),
            request.getMode(), request.getBeneficiaryAccount(), request.getReferenceNumber()
        );
        disbursement.setRemarks(request.getRemarks());
        disbursement.setCreatedBy(request.getCreatedBy());
        disbursement.setCumulativeBalance(cumulativeBalance);
        disbursement.setIsActual(true); // Mark as ACTUAL disbursement
        disbursement.setCreatedAt(LocalDateTime.now());
        
        // Save disbursement (triggers will update cumulative balance and audit log)
        DisbursementEntity savedDisbursement = saveDisbursement(disbursement);
        
        // Create event history entry
        createEventHistory(loan, LoanEventHistoryEntity.EventType.DISBURSEMENT, 
            "Disbursement of ₹" + request.getDisbursedAmount() + " via " + request.getMode(), 
            request.getDisbursedAmount().toString(), request.getCreatedBy());
        
        // Update loan's total disbursed amount
        loan.setTotalDisbursed(cumulativeBalance);
        loan.setUpdatedAt(LocalDateTime.now());
        loanRepository.save(loan);
        
        // Auto-generate KFS for disbursement change
        try {
            kfsService.autoGenerateKFS(loanId, KFSTriggerEvent.DISBURSEMENT_CHANGE, request.getCreatedBy());
        } catch (Exception e) {
            // Log error but don't fail the disbursement
            System.err.println("Failed to auto-generate KFS for disbursement: " + e.getMessage());
        }
        
        return savedDisbursement;
    }
    
    // Rate Change Management
    public RatePhaseEntityV2 addRateChange(String loanId, RateChangeRequest request) {
        LoanEntityV2 loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new RuntimeException("Loan not found: " + loanId));
        
        RatePhaseEntityV2 newRatePhase = new RatePhaseEntityV2(
            loan, request.getEffectiveFrom(), request.getBenchmark(),
            request.getBenchmarkRate(), request.getSpread(), request.getFinalRate()
        );
        newRatePhase.setCreatedBy(request.getCreatedBy());
        
        // Set loan type for rate change
        if (request.getLoanType() != null) {
            try {
                newRatePhase.setLoanType(RatePhaseEntityV2.LoanType.valueOf(request.getLoanType()));
            } catch (IllegalArgumentException e) {
                // Default to FIXED_TENURE if invalid value
                newRatePhase.setLoanType(RatePhaseEntityV2.LoanType.FIXED_TENURE);
            }
        } else {
            newRatePhase.setLoanType(RatePhaseEntityV2.LoanType.FIXED_TENURE);
        }
        
        // Save rate phase (triggers will close previous phase and create audit log)
        RatePhaseEntityV2 savedRatePhase = saveRatePhase(newRatePhase);
        
        // Create event history entry
        createEventHistory(loan, LoanEventHistoryEntity.EventType.RATE_CHANGE, 
            "Rate changed to " + request.getFinalRate() + "% effective from " + request.getEffectiveFrom(), 
            request.getFinalRate().toString(), request.getCreatedBy());
        
        // Auto-generate KFS for rate change
        try {
            kfsService.autoGenerateKFS(loanId, KFSTriggerEvent.RATE_CHANGE, request.getCreatedBy());
        } catch (Exception e) {
            // Log error but don't fail the rate change
            System.err.println("Failed to auto-generate KFS for rate change: " + e.getMessage());
        }
        
        return savedRatePhase;
    }
    
    // Charge Management
    public LoanChargeEntity addCharge(String loanId, ChargeRequest request) {
        LoanEntityV2 loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new RuntimeException("Loan not found: " + loanId));
        
        LoanChargeEntity charge = new LoanChargeEntity(
            loan, request.getChargeType(), request.getAmount(),
            request.getAppliedOnDate(), request.getAppliedOnDate(), request.getIsUpfront()
        );
        charge.setDueDate(request.getDueDate());
        charge.setTaxAmount(request.getTaxAmount());
        charge.setRemarks(request.getRemarks());
        charge.setCreatedBy(request.getCreatedBy());
        
        // Save charge (triggers will create audit log)
        LoanChargeEntity savedCharge = saveCharge(charge);
        
        // Create event history entry
        createEventHistory(loan, LoanEventHistoryEntity.EventType.CHARGE_ADDED, 
            "Charge applied: " + request.getChargeType() + " of ₹" + request.getAmount(), 
            request.getAmount().toString(), request.getCreatedBy());
        
        return savedCharge;
    }
    
    // Loan Details with Full Context
    public Optional<LoanEntityV2> getLoanWithDetails(String loanId) {
        return loanRepository.findLoanWithDetails(loanId);
    }
    
    // Helper Methods
    private String generateNextLoanId() {
        Optional<Integer> maxNumber = loanRepository.findMaxLoanNumber();
        int nextNumber = maxNumber.orElse(0) + 1;
        return String.format("L%03d", nextNumber);
    }
    
    // Repository operations
    private DisbursementEntity saveDisbursement(DisbursementEntity disbursement) {
        return disbursementRepository.save(disbursement);
    }
    
    private RatePhaseEntityV2 saveRatePhase(RatePhaseEntityV2 ratePhase) {
        return ratePhaseRepository.save(ratePhase);
    }
    
    private LoanChargeEntity saveCharge(LoanChargeEntity charge) {
        return loanChargeRepository.save(charge);
    }
    
    // Event History
    public List<LoanEventHistoryEntity> getLoanEventHistory(String loanId) {
        return eventHistoryRepository.findByLoanLoanIdOrderByEventTimestampDesc(loanId);
    }
    
    private void createEventHistory(LoanEntityV2 loan, LoanEventHistoryEntity.EventType eventType, 
                                   String description, String newValue, String changedBy) {
        LoanEventHistoryEntity historyEntry = new LoanEventHistoryEntity(
            loan, eventType, description, newValue, changedBy
        );
        historyEntry.setChangeDate(LocalDateTime.now());
        eventHistoryRepository.save(historyEntry);
    }
    
    // Disbursement History - return only ACTUAL disbursements for frontend display
    public List<DisbursementEntity> getDisbursementHistory(String loanId) {
        return disbursementRepository.findActualDisbursementsByLoanId(loanId);
    }
    
    // Rate Phase History
    public List<RatePhaseEntityV2> getRatePhaseHistory(String loanId) {
        return ratePhaseRepository.findByLoanLoanIdOrderByEffectiveFromAsc(loanId);
    }
    
    // Charge History
    public List<LoanChargeEntity> getChargeHistory(String loanId) {
        return loanChargeRepository.findByLoanLoanIdOrderByCreatedAtDesc(loanId);
    }
    
    // Missing methods for controller
    public Optional<LoanEntityV2> getLoanById(String loanId) {
        return loanRepository.findById(loanId);
    }
    
    public List<LoanEntityV2> getLoansForCustomer(String customerId) {
        return loanRepository.findByCustomerCustomerId(customerId);
    }
    
    public List<DisbursementEntity> getDisbursements(String loanId) {
        // CALC-* loans are now stored directly with their CALC-* ID as loanId
        return getDisbursementHistory(loanId);
    }
    
    public List<RatePhaseEntityV2> getRatePhases(String loanId) {
        return getRatePhaseHistory(loanId);
    }
    
    public List<LoanChargeEntity> getCharges(String loanId) {
        return getChargeHistory(loanId);
    }
}

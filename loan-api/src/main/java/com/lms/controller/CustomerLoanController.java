package com.lms.controller;

import com.lms.dto.*;
import com.lms.entity.*;
import com.lms.service.CustomerLoanService;
import com.lms.service.LoanCalculationService;
import com.lms.service.KFSGenerationService;
import com.lms.service.DisbursementScheduleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v2")
@CrossOrigin(origins = "*")
public class CustomerLoanController {
    
    @Autowired
    private CustomerLoanService customerLoanService;
    
    @Autowired
    private LoanCalculationService loanCalculationService;
    
    @Autowired
    private KFSGenerationService kfsGenerationService;
    
    @Autowired
    private DisbursementScheduleService disbursementScheduleService;
    
    // =====================================================
    // CUSTOMER ENDPOINTS
    // =====================================================
    
    @PostMapping("/customer")
    public ResponseEntity<CustomerEntity> createCustomer(@Valid @RequestBody CustomerRequest request) {
        try {
            CustomerEntity customer = customerLoanService.createCustomer(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(customer);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/customer/search")
    public ResponseEntity<?> searchCustomers(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String name) {
        try {
            // Validate that at least one search parameter is provided
            if ((q == null || q.trim().isEmpty()) && 
                (email == null || email.trim().isEmpty()) && 
                (phone == null || phone.trim().isEmpty()) && 
                (name == null || name.trim().isEmpty())) {
                return ResponseEntity.badRequest().body("At least one search parameter is required");
            }
            
            // Use email parameter if provided, otherwise use general query
            String searchTerm = email != null ? email : (phone != null ? phone : (name != null ? name : q));
            
            List<CustomerEntity> customers = customerLoanService.searchCustomers(searchTerm);
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            // Log the error and return a proper error response
            System.err.println("Error searching customers: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error searching customers: " + e.getMessage());
        }
    }
    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getCustomer(@PathVariable String customerId) {
        try {
            // Validate customer ID format
            if (customerId == null || customerId.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Customer ID is required");
            }
            
            Optional<CustomerEntity> customer = customerLoanService.getCustomerById(customerId);
            return customer.map(c -> ResponseEntity.ok(c))
                          .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            System.err.println("Error retrieving customer: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving customer: " + e.getMessage());
        }
    }
    
    @GetMapping("/customer/{customerId}/loans")
    public ResponseEntity<List<LoanResponseDTO>> getCustomerLoans(@PathVariable String customerId) {
        List<LoanEntityV2> loans = customerLoanService.getCustomerLoans(customerId);
        List<LoanResponseDTO> response = loans.stream()
            .map(LoanResponseDTO::new)
            .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/customer/{customerId}/loan")
    public ResponseEntity<?> createLoanForCustomer(@PathVariable String customerId, @RequestBody LoanRequestV2 request) {
        try {
            // Set the customer ID from path parameter
            request.setCustomerId(customerId);
            LoanEntityV2 loan = customerLoanService.createLoan(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new LoanResponseDTO(loan));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/customer/{customerId}/active-loans")
    public ResponseEntity<List<LoanEntityV2>> getActiveLoans(@PathVariable String customerId) {
        List<LoanEntityV2> activeLoans = customerLoanService.getActiveLoansForCustomer(customerId);
        return ResponseEntity.ok(activeLoans);
    }
    
    // =====================================================
    // LOAN ENDPOINTS
    // =====================================================
    
    @PostMapping("/loan")
    public ResponseEntity<LoanEntityV2> createLoan(@Valid @RequestBody LoanRequestV2 request) {
        try {
            LoanEntityV2 loan = customerLoanService.createLoan(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(loan);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/loan/{loanId}")
    public ResponseEntity<LoanResponseDTO> getLoan(@PathVariable String loanId) {
        Optional<LoanEntityV2> loan = customerLoanService.getLoanById(loanId);
        return loan.map(l -> ResponseEntity.ok(new LoanResponseDTO(l)))
                  .orElse(ResponseEntity.notFound().build());
    }
    
    // =====================================================
    // CUSTOMER-CENTRIC WORKFLOW ENDPOINTS
    // =====================================================
    
    @PostMapping("/customer/{customerId}/disbursement")
    public ResponseEntity<?> addDisbursementByCustomer(
            @PathVariable String customerId,
            @Valid @RequestBody DisbursementRequest request) {
        try {
            System.out.println("=== CONTROLLER DEBUG: Customer disbursement request ===");
            System.out.println("Customer ID: " + customerId);
            System.out.println("Request: " + request);
            System.out.println("Disbursed Amount: " + request.getDisbursedAmount());
            System.out.println("Disbursement Date: " + request.getDisbursementDate());
            System.out.println("Mode: " + request.getMode());
            
            // Resolve customer to loan
            String loanId = customerLoanService.resolveCustomerToLoan(customerId);
            System.out.println("Resolved Loan ID: " + loanId);
            
            DisbursementEntity disbursement = customerLoanService.addDisbursement(loanId, request);
            System.out.println("Disbursement created successfully: " + disbursement.getDisbursementId());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(new DisbursementResponseDTO(disbursement));
        } catch (RuntimeException e) {
            System.err.println("ERROR in customer disbursement: " + e.getMessage());
            e.printStackTrace();
            
            if (e.getMessage().contains("Multiple active loans")) {
                // Return loan options for user selection
                List<LoanEntityV2> activeLoans = customerLoanService.getActiveLoansForCustomer(customerId);
                return ResponseEntity.status(HttpStatus.MULTIPLE_CHOICES).body(activeLoans);
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/customer/{customerId}/rate-change")
    public ResponseEntity<?> addRateChangeByCustomer(
            @PathVariable String customerId,
            @Valid @RequestBody RateChangeRequest request) {
        try {
            String loanId = customerLoanService.resolveCustomerToLoan(customerId);
            RatePhaseEntityV2 ratePhase = customerLoanService.addRateChange(loanId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new RatePhaseResponseDTO(ratePhase));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Multiple active loans")) {
                List<LoanEntityV2> activeLoans = customerLoanService.getActiveLoansForCustomer(customerId);
                return ResponseEntity.status(HttpStatus.MULTIPLE_CHOICES).body(activeLoans);
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/customer/{customerId}/charge")
    public ResponseEntity<?> addChargeByCustomer(
            @PathVariable String customerId,
            @Valid @RequestBody ChargeRequest request) {
        try {
            String loanId = customerLoanService.resolveCustomerToLoan(customerId);
            LoanChargeEntity charge = customerLoanService.addCharge(loanId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new ChargeResponseDTO(charge));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Multiple active loans")) {
                List<LoanEntityV2> activeLoans = customerLoanService.getActiveLoansForCustomer(customerId);
                return ResponseEntity.status(HttpStatus.MULTIPLE_CHOICES).body(activeLoans);
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // =====================================================
    // DIRECT LOAN ENDPOINTS
    // =====================================================
    
    @PostMapping("/loan/{loanId}/disbursement")
    public ResponseEntity<?> addDisbursement(
            @PathVariable String loanId,
            @Valid @RequestBody DisbursementRequest request) {
        try {
            System.out.println("=== CONTROLLER DEBUG: Direct loan disbursement request ===");
            System.out.println("Loan ID: " + loanId);
            System.out.println("Request: " + request);
            System.out.println("Disbursed Amount: " + request.getDisbursedAmount());
            System.out.println("Disbursement Date: " + request.getDisbursementDate());
            System.out.println("Mode: " + request.getMode());
            
            DisbursementEntity disbursement = customerLoanService.addDisbursement(loanId, request);
            System.out.println("Direct disbursement created successfully: " + disbursement.getDisbursementId());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(new DisbursementResponseDTO(disbursement));
        } catch (RuntimeException e) {
            System.err.println("ERROR in direct loan disbursement: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/loan/{loanId}/rate-change")
    public ResponseEntity<?> addRateChange(
            @PathVariable String loanId,
            @Valid @RequestBody RateChangeRequest request) {
        try {
            RatePhaseEntityV2 ratePhase = customerLoanService.addRateChange(loanId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new RatePhaseResponseDTO(ratePhase));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/loan/{loanId}/charge")
    public ResponseEntity<?> addCharge(
            @PathVariable String loanId,
            @Valid @RequestBody ChargeRequest request) {
        try {
            LoanChargeEntity charge = customerLoanService.addCharge(loanId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new ChargeResponseDTO(charge));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // =====================================================
    // KFS AND HISTORY ENDPOINTS
    // =====================================================
    
    @GetMapping("/loan/{loanId}/kfs")
    public ResponseEntity<?> generateKFS(@PathVariable String loanId) {
        try {
            Object kfs = kfsGenerationService.generateKFS(loanId);
            return ResponseEntity.ok(kfs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to generate KFS: " + e.getMessage());
        }
    }
    
    @GetMapping("/loan/{loanId}/schedule")
    public ResponseEntity<List<AmortizationEntryResponse>> getAmortizationSchedule(@PathVariable String loanId) {
        try {
            List<AmortizationEntryResponse> schedule = loanCalculationService.generateAmortizationSchedule(loanId);
            return ResponseEntity.ok(schedule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/loan/{loanId}/summary")
    public ResponseEntity<LoanCalculationResponse> getLoanSummary(@PathVariable String loanId) {
        try {
            LoanCalculationResponse summary = loanCalculationService.calculateLoan(loanId);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/loan/{loanId}/history")
    public ResponseEntity<List<LoanEventHistoryEntity>> getLoanHistory(@PathVariable String loanId) {
        try {
            List<LoanEventHistoryEntity> history = customerLoanService.getLoanEventHistory(loanId);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/loan/{loanId}/disbursements")
    public ResponseEntity<List<DisbursementResponseDTO>> getDisbursements(@PathVariable String loanId) {
        List<DisbursementEntity> disbursements = customerLoanService.getDisbursements(loanId);
        List<DisbursementResponseDTO> response = disbursements.stream()
            .map(DisbursementResponseDTO::new)
            .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/loan/{loanId}/rate-phases")
    public ResponseEntity<List<RatePhaseResponseDTO>> getRatePhases(@PathVariable String loanId) {
        List<RatePhaseEntityV2> ratePhases = customerLoanService.getRatePhases(loanId);
        List<RatePhaseResponseDTO> response = ratePhases.stream()
            .map(RatePhaseResponseDTO::new)
            .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/loan/{loanId}/rate-phase")
    public ResponseEntity<?> addRatePhase(@PathVariable String loanId, @RequestBody RateChangeRequest request) {
        try {
            RatePhaseEntityV2 ratePhase = customerLoanService.addRateChange(loanId, request);
            return ResponseEntity.ok(new RatePhaseResponseDTO(ratePhase));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/loan/{loanId}/charges")
    public ResponseEntity<List<ChargeResponseDTO>> getCharges(@PathVariable String loanId) {
        List<LoanChargeEntity> charges = customerLoanService.getCharges(loanId);
        List<ChargeResponseDTO> response = charges.stream()
            .map(ChargeResponseDTO::new)
            .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(response);
    }
    
    
    @GetMapping("/customer/{customerId}/kfs")
    public ResponseEntity<?> generateKFSByCustomer(@PathVariable String customerId) {
        try {
            String loanId = customerLoanService.resolveCustomerToLoan(customerId);
            Object kfs = kfsGenerationService.generateKFS(loanId);
            return ResponseEntity.ok(kfs);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Multiple active loans")) {
                List<LoanEntityV2> activeLoans = customerLoanService.getActiveLoansForCustomer(customerId);
                return ResponseEntity.status(HttpStatus.MULTIPLE_CHOICES).body(activeLoans);
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // =====================================================
    // DISBURSEMENT SCHEDULE ENDPOINTS
    // =====================================================
    
    @GetMapping("/loan/{loanId}/disbursement-schedule")
    public ResponseEntity<?> getDisbursementSchedule(@PathVariable String loanId) {
        try {
            DisbursementScheduleResponse schedule = disbursementScheduleService.getDisbursementSchedule(loanId);
            return ResponseEntity.ok(schedule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to get disbursement schedule: " + e.getMessage());
        }
    }
    
    @PutMapping("/loan/{loanId}/disbursement-schedule")
    public ResponseEntity<?> updateFutureDisbursements(
            @PathVariable String loanId,
            @Valid @RequestBody DisbursementScheduleUpdateRequest request) {
        try {
            DisbursementScheduleResponse updatedSchedule = disbursementScheduleService.updateFutureDisbursements(loanId, request);
            return ResponseEntity.ok(updatedSchedule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to update disbursement schedule: " + e.getMessage());
        }
    }
    
    @PostMapping("/loan/{loanId}/disbursement/{disbursementId}/mark-actual")
    public ResponseEntity<?> markDisbursementAsActual(
            @PathVariable String loanId,
            @PathVariable Long disbursementId,
            @RequestParam String updatedBy) {
        try {
            DisbursementEntity disbursement = disbursementScheduleService.markDisbursementAsActual(loanId, disbursementId, updatedBy);
            return ResponseEntity.ok(new DisbursementResponseDTO(disbursement));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to mark disbursement as actual: " + e.getMessage());
        }
    }
}

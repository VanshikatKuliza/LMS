package com.lms.service;

import com.lms.dto.ChargeRequest;
import com.lms.entity.LoanChargeEntity;
import com.lms.entity.LoanEntityV2;
import com.lms.exception.LoanNotFoundException;
import com.lms.repository.LoanChargeRepository;
import com.lms.repository.LoanRepositoryV2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class LoanChargeService {
    
    private static final Logger logger = LoggerFactory.getLogger(LoanChargeService.class);
    
    @Autowired
    private LoanChargeRepository loanChargeRepository;
    
    @Autowired
    private LoanRepositoryV2 loanRepository;
    
    /**
     * Create a new charge for a loan
     */
    public LoanChargeEntity createLoanCharge(String loanId, ChargeRequest request) {
        logger.info("Creating loan charge for loan: {}, type: {}", loanId, request.getChargeType());
        
        // Validate loan exists
        LoanEntityV2 loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + loanId));
        
        // Create loan charge entity
        LoanChargeEntity loanCharge = new LoanChargeEntity();
        loanCharge.setLoan(loan);
        loanCharge.setChargeType(request.getChargeType());
        loanCharge.setAmount(request.getAmount());
        loanCharge.setChargeDate(request.getChargeDate() != null ? request.getChargeDate() : request.getAppliedOnDate());
        loanCharge.setAppliedOnDate(request.getAppliedOnDate());
        loanCharge.setDescription(request.getDescription());
        loanCharge.setIsUpfront(request.getIsUpfront());
        loanCharge.setDueDate(request.getDueDate());
        loanCharge.setTaxAmount(request.getTaxAmount());
        loanCharge.setRemarks(request.getRemarks());
        loanCharge.setCreatedAt(LocalDateTime.now());
        loanCharge.setCreatedBy(request.getCreatedBy());
        
        // Save loan charge
        loanCharge = loanChargeRepository.save(loanCharge);
        
        logger.info("Loan charge created successfully with ID: {}", loanCharge.getChargeId());
        return loanCharge;
    }
    
    /**
     * Get all charges for a loan
     */
    public List<LoanChargeEntity> getChargesByLoan(String loanId) {
        logger.info("Retrieving charges for loan: {}", loanId);
        
        // Validate loan exists
        if (!loanRepository.existsById(loanId)) {
            throw new LoanNotFoundException("Loan not found: " + loanId);
        }
        
        return loanChargeRepository.findByLoanLoanIdOrderByCreatedAtDesc(loanId);
    }
    
    /**
     * Update loan charge
     */
    public LoanChargeEntity updateLoanCharge(Long chargeId, ChargeRequest request) {
        logger.info("Updating loan charge: {}", chargeId);
        
        LoanChargeEntity loanCharge = loanChargeRepository.findById(chargeId)
            .orElseThrow(() -> new RuntimeException("Loan charge not found: " + chargeId));
        
        loanCharge.setChargeType(request.getChargeType());
        loanCharge.setAmount(request.getAmount());
        loanCharge.setChargeDate(request.getChargeDate());
        loanCharge.setDescription(request.getDescription());
        loanCharge.setUpdatedAt(LocalDateTime.now());
        loanCharge.setUpdatedBy(request.getCreatedBy());
        
        loanCharge = loanChargeRepository.save(loanCharge);
        
        logger.info("Loan charge updated successfully: {}", chargeId);
        return loanCharge;
    }
}

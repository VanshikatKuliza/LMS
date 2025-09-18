package com.lms.dto;

import com.lms.entity.DisbursementEntity;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public class FutureDisbursementRequest {
    
    private Long disbursementId; // null for new disbursements, set for existing ones
    
    @NotNull(message = "Disbursed amount is required")
    @Positive(message = "Disbursed amount must be positive")
    private BigDecimal disbursedAmount;
    
    @NotNull(message = "Disbursement date is required")
    private LocalDate disbursementDate;
    
    @NotNull(message = "Disbursement mode is required")
    private DisbursementEntity.DisbursementMode mode;
    
    private String beneficiaryAccount;
    private String referenceNumber;
    private String remarks;
    
    // Constructors
    public FutureDisbursementRequest() {}
    
    public FutureDisbursementRequest(BigDecimal disbursedAmount, LocalDate disbursementDate, 
                                   DisbursementEntity.DisbursementMode mode) {
        this.disbursedAmount = disbursedAmount;
        this.disbursementDate = disbursementDate;
        this.mode = mode;
    }
    
    // Getters and Setters
    public Long getDisbursementId() {
        return disbursementId;
    }
    
    public void setDisbursementId(Long disbursementId) {
        this.disbursementId = disbursementId;
    }
    
    public BigDecimal getDisbursedAmount() {
        return disbursedAmount;
    }
    
    public void setDisbursedAmount(BigDecimal disbursedAmount) {
        this.disbursedAmount = disbursedAmount;
    }
    
    public LocalDate getDisbursementDate() {
        return disbursementDate;
    }
    
    public void setDisbursementDate(LocalDate disbursementDate) {
        this.disbursementDate = disbursementDate;
    }
    
    public DisbursementEntity.DisbursementMode getMode() {
        return mode;
    }
    
    public void setMode(DisbursementEntity.DisbursementMode mode) {
        this.mode = mode;
    }
    
    public String getBeneficiaryAccount() {
        return beneficiaryAccount;
    }
    
    public void setBeneficiaryAccount(String beneficiaryAccount) {
        this.beneficiaryAccount = beneficiaryAccount;
    }
    
    public String getReferenceNumber() {
        return referenceNumber;
    }
    
    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}

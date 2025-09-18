package com.lms.dto;

import com.lms.entity.DisbursementEntity;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class DisbursementRequest {
    
    @NotNull(message = "Disbursed amount is required")
    @DecimalMin(value = "1.00", message = "Disbursed amount must be positive")
    private BigDecimal disbursedAmount;
    
    @NotNull(message = "Disbursement date is required")
    private LocalDate disbursementDate;
    
    @NotNull(message = "Disbursement mode is required")
    private DisbursementEntity.DisbursementMode mode;
    
    private String beneficiaryAccount;
    
    private String referenceNumber;
    private String remarks;
    private String createdBy;
    
    // Constructors
    public DisbursementRequest() {}
    
    public DisbursementRequest(BigDecimal disbursedAmount, LocalDate disbursementDate, 
                              DisbursementEntity.DisbursementMode mode, String beneficiaryAccount) {
        this.disbursedAmount = disbursedAmount;
        this.disbursementDate = disbursementDate;
        this.mode = mode;
        this.beneficiaryAccount = beneficiaryAccount;
    }
    
    // Getters and Setters
    public BigDecimal getDisbursedAmount() { return disbursedAmount; }
    public void setDisbursedAmount(BigDecimal disbursedAmount) { this.disbursedAmount = disbursedAmount; }
    
    public LocalDate getDisbursementDate() { return disbursementDate; }
    public void setDisbursementDate(LocalDate disbursementDate) { this.disbursementDate = disbursementDate; }
    
    public DisbursementEntity.DisbursementMode getMode() { return mode; }
    public void setMode(DisbursementEntity.DisbursementMode mode) { this.mode = mode; }
    
    public String getBeneficiaryAccount() { return beneficiaryAccount; }
    public void setBeneficiaryAccount(String beneficiaryAccount) { this.beneficiaryAccount = beneficiaryAccount; }
    
    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    // Alias methods for compatibility with service methods
    public Double getAmount() { return disbursedAmount.doubleValue(); }
    public String getDescription() { return remarks; }
    public String getLoanId() { return null; } // Not applicable for disbursement requests
}

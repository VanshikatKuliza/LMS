package com.lms.dto;

import com.lms.entity.LoanChargeEntity;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ChargeRequest {
    
    @NotNull(message = "Charge type is required")
    private LoanChargeEntity.ChargeType chargeType;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be positive")
    private BigDecimal amount;
    
    private Boolean isUpfront = true;
    
    @NotNull(message = "Applied on date is required")
    private LocalDate appliedOnDate;
    
    private LocalDate dueDate;
    
    @DecimalMin(value = "0.00", message = "Tax amount cannot be negative")
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    private String remarks;
    private String createdBy;
    private String description;
    private LocalDate chargeDate;
    
    // Constructors
    public ChargeRequest() {}
    
    public ChargeRequest(LoanChargeEntity.ChargeType chargeType, BigDecimal amount, LocalDate appliedOnDate) {
        this.chargeType = chargeType;
        this.amount = amount;
        this.appliedOnDate = appliedOnDate;
    }
    
    // Getters and Setters
    public LoanChargeEntity.ChargeType getChargeType() { return chargeType; }
    public void setChargeType(LoanChargeEntity.ChargeType chargeType) { this.chargeType = chargeType; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public Boolean getIsUpfront() { return isUpfront; }
    public void setIsUpfront(Boolean isUpfront) { this.isUpfront = isUpfront; }
    
    public LocalDate getAppliedOnDate() { return appliedOnDate; }
    public void setAppliedOnDate(LocalDate appliedOnDate) { this.appliedOnDate = appliedOnDate; }
    
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public LocalDate getChargeDate() { return chargeDate; }
    public void setChargeDate(LocalDate chargeDate) { this.chargeDate = chargeDate; }
}

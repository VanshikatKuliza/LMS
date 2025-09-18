package com.lms.dto;

import com.lms.entity.LoanChargeEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ChargeResponseDTO {
    private Long chargeId;
    private String loanId;
    private String chargeType;
    private BigDecimal amount;
    private Boolean isUpfront;
    private LocalDate appliedOnDate;
    private LocalDate dueDate;
    private BigDecimal taxAmount;
    private String remarks;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;

    // Constructor
    public ChargeResponseDTO() {}

    public ChargeResponseDTO(LoanChargeEntity charge) {
        this.chargeId = charge.getChargeId();
        this.loanId = charge.getLoan() != null ? charge.getLoan().getLoanId() : null;
        this.chargeType = charge.getChargeType() != null ? charge.getChargeType().name() : null;
        this.amount = charge.getAmount();
        this.isUpfront = charge.getIsUpfront();
        this.appliedOnDate = charge.getAppliedOnDate();
        this.dueDate = charge.getDueDate();
        this.taxAmount = charge.getTaxAmount();
        this.remarks = charge.getRemarks();
        this.description = charge.getDescription();
        this.createdAt = charge.getCreatedAt();
        this.updatedAt = charge.getUpdatedAt();
        this.createdBy = charge.getCreatedBy();
    }

    // Getters and Setters
    public Long getChargeId() { return chargeId; }
    public void setChargeId(Long chargeId) { this.chargeId = chargeId; }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getChargeType() { return chargeType; }
    public void setChargeType(String chargeType) { this.chargeType = chargeType; }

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

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}

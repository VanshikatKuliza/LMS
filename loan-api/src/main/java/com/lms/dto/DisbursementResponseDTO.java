package com.lms.dto;

import com.lms.entity.DisbursementEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DisbursementResponseDTO {
    private Long disbursementId;
    private String loanId;
    private BigDecimal disbursedAmount;
    private BigDecimal amount; // Add amount field for frontend compatibility
    private BigDecimal cumulativeBalance; // Add cumulative balance field
    private LocalDate disbursementDate;
    private String mode;
    private String beneficiaryAccount;
    private String remarks;
    private String description;
    private Boolean isActual;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;

    // Constructor
    public DisbursementResponseDTO() {}

    public DisbursementResponseDTO(DisbursementEntity disbursement) {
        this.disbursementId = disbursement.getDisbursementId();
        this.loanId = disbursement.getLoan() != null ? disbursement.getLoan().getLoanId() : null;
        this.disbursedAmount = disbursement.getDisbursedAmount();
        this.amount = disbursement.getDisbursedAmount(); // Set amount field for frontend
        this.cumulativeBalance = disbursement.getCumulativeBalance(); // Set cumulative balance
        this.disbursementDate = disbursement.getDisbursementDate();
        this.mode = disbursement.getMode() != null ? disbursement.getMode().name() : null;
        this.beneficiaryAccount = disbursement.getBeneficiaryAccount();
        this.remarks = disbursement.getRemarks();
        this.description = disbursement.getDescription();
        this.isActual = disbursement.getIsActual();
        this.createdAt = disbursement.getCreatedAt();
        this.updatedAt = disbursement.getUpdatedAt();
        this.createdBy = disbursement.getCreatedBy();
    }

    // Getters and Setters
    public Long getDisbursementId() { return disbursementId; }
    public void setDisbursementId(Long disbursementId) { this.disbursementId = disbursementId; }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public BigDecimal getDisbursedAmount() { return disbursedAmount; }
    public void setDisbursedAmount(BigDecimal disbursedAmount) { this.disbursedAmount = disbursedAmount; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getCumulativeBalance() { return cumulativeBalance; }
    public void setCumulativeBalance(BigDecimal cumulativeBalance) { this.cumulativeBalance = cumulativeBalance; }

    public LocalDate getDisbursementDate() { return disbursementDate; }
    public void setDisbursementDate(LocalDate disbursementDate) { this.disbursementDate = disbursementDate; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getBeneficiaryAccount() { return beneficiaryAccount; }
    public void setBeneficiaryAccount(String beneficiaryAccount) { this.beneficiaryAccount = beneficiaryAccount; }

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

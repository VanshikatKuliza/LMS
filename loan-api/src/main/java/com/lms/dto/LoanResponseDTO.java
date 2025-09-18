package com.lms.dto;

import com.lms.entity.LoanEntityV2;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LoanResponseDTO {
    private String loanId;
    private String customerId;
    private BigDecimal sanctionAmount;
    private LocalDate sanctionedDate;
    private Integer tenureMonths;
    private String loanType;
    private String compoundingFrequency;
    private String status;
    private BigDecimal totalDisbursed;
    private BigDecimal outstandingPrincipal;
    private BigDecimal totalInterestPaid;
    private BigDecimal totalCharges;
    private LocalDate maturityDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;

    // Constructor
    public LoanResponseDTO() {}

    public LoanResponseDTO(LoanEntityV2 loan) {
        this.loanId = loan.getLoanId();
        this.customerId = loan.getCustomer() != null ? loan.getCustomer().getCustomerId() : null;
        this.sanctionAmount = loan.getSanctionAmount();
        this.sanctionedDate = loan.getSanctionedDate();
        this.tenureMonths = loan.getTenureMonths();
        this.loanType = loan.getLoanType() != null ? loan.getLoanType().name() : null;
        this.compoundingFrequency = loan.getCompoundingFrequency() != null ? loan.getCompoundingFrequency().name() : null;
        this.status = loan.getStatus() != null ? loan.getStatus().name() : null;
        this.totalDisbursed = loan.getTotalDisbursed();
        this.outstandingPrincipal = loan.getOutstandingPrincipal();
        this.totalInterestPaid = loan.getTotalInterestPaid();
        this.totalCharges = loan.getTotalCharges();
        this.maturityDate = loan.getMaturityDate();
        this.createdAt = loan.getCreatedAt();
        this.updatedAt = loan.getUpdatedAt();
        this.createdBy = loan.getCreatedBy();
    }

    // Getters and Setters
    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public BigDecimal getSanctionAmount() { return sanctionAmount; }
    public void setSanctionAmount(BigDecimal sanctionAmount) { this.sanctionAmount = sanctionAmount; }

    public LocalDate getSanctionedDate() { return sanctionedDate; }
    public void setSanctionedDate(LocalDate sanctionedDate) { this.sanctionedDate = sanctionedDate; }

    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }

    public String getLoanType() { return loanType; }
    public void setLoanType(String loanType) { this.loanType = loanType; }

    public String getCompoundingFrequency() { return compoundingFrequency; }
    public void setCompoundingFrequency(String compoundingFrequency) { this.compoundingFrequency = compoundingFrequency; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getTotalDisbursed() { return totalDisbursed; }
    public void setTotalDisbursed(BigDecimal totalDisbursed) { this.totalDisbursed = totalDisbursed; }

    public BigDecimal getOutstandingPrincipal() { return outstandingPrincipal; }
    public void setOutstandingPrincipal(BigDecimal outstandingPrincipal) { this.outstandingPrincipal = outstandingPrincipal; }

    public BigDecimal getTotalInterestPaid() { return totalInterestPaid; }
    public void setTotalInterestPaid(BigDecimal totalInterestPaid) { this.totalInterestPaid = totalInterestPaid; }

    public BigDecimal getTotalCharges() { return totalCharges; }
    public void setTotalCharges(BigDecimal totalCharges) { this.totalCharges = totalCharges; }

    public LocalDate getMaturityDate() { return maturityDate; }
    public void setMaturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}

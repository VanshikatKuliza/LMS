package com.lms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_charges")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class LoanChargeEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "charge_id")
    private Long chargeId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    private LoanEntityV2 loan;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "charge_type", nullable = false)
    private ChargeType chargeType;
    
    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal amount;
    
    @Column(name = "is_upfront")
    private Boolean isUpfront = true;
    
    @Column(name = "charge_date", nullable = false)
    private LocalDate chargeDate;
    
    @Column(name = "applied_on_date", nullable = false)
    private LocalDate appliedOnDate;
    
    @Column(name = "due_date")
    private LocalDate dueDate;
    
    @Column(name = "paid_amount", precision = 15, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;
    
    @Column(name = "tax_amount", precision = 15, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    @Column(columnDefinition = "TEXT")
    private String remarks;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "updated_by", length = 100)
    private String updatedBy;
    
    public enum ChargeType {
        PROCESSING, LEGAL, INSURANCE, VALUATION, DOCUMENTATION, 
        PENALTY, FORECLOSURE, PREPAYMENT
    }
    
    // Constructors
    public LoanChargeEntity() {}
    
    public LoanChargeEntity(LoanEntityV2 loan, ChargeType chargeType, BigDecimal amount, 
                           LocalDate chargeDate, LocalDate appliedOnDate, Boolean isUpfront) {
        this.loan = loan;
        this.chargeType = chargeType;
        this.amount = amount;
        this.chargeDate = chargeDate;
        this.appliedOnDate = appliedOnDate;
        this.isUpfront = isUpfront;
        this.createdAt = LocalDateTime.now();
    }
    
    // Computed property for outstanding amount
    public BigDecimal getOutstandingAmount() {
        return amount.subtract(paidAmount);
    }
    
    // Getters and Setters
    public Long getChargeId() { return chargeId; }
    public void setChargeId(Long chargeId) { this.chargeId = chargeId; }
    
    public LoanEntityV2 getLoan() { return loan; }
    public void setLoan(LoanEntityV2 loan) { this.loan = loan; }
    
    public ChargeType getChargeType() { return chargeType; }
    public void setChargeType(ChargeType chargeType) { this.chargeType = chargeType; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public Boolean getIsUpfront() { return isUpfront; }
    public void setIsUpfront(Boolean isUpfront) { this.isUpfront = isUpfront; }
    
    public LocalDate getChargeDate() { return chargeDate; }
    public void setChargeDate(LocalDate chargeDate) { this.chargeDate = chargeDate; }
    
    public LocalDate getAppliedOnDate() { return appliedOnDate; }
    public void setAppliedOnDate(LocalDate appliedOnDate) { this.appliedOnDate = appliedOnDate; }
    
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
}

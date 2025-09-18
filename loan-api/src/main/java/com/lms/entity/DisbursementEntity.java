package com.lms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "disbursements")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DisbursementEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "disbursement_id")
    private Long disbursementId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    @JsonIgnoreProperties({"ratePhases", "disbursements", "charges", "eventHistory"})
    private LoanEntityV2 loan;
    
    @Column(name = "disbursed_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal disbursedAmount;
    
    @Column(name = "disbursement_date", nullable = false)
    private LocalDate disbursementDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DisbursementMode mode;
    
    @Column(name = "cumulative_balance", precision = 15, scale = 2)
    private BigDecimal cumulativeBalance;
    
    @Column(name = "beneficiary_account", length = 50)
    private String beneficiaryAccount;
    
    @Column(name = "reference_number", length = 100)
    private String referenceNumber;
    
    @Column(columnDefinition = "TEXT")
    private String remarks;
    
    @Column(name = "is_actual", nullable = false)
    private Boolean isActual = false; // false = planned, true = actual disbursement
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    public enum DisbursementMode {
        NEFT, RTGS, IMPS, CASH, CHEQUE
    }
    
    // Constructors
    public DisbursementEntity() {}
    
    public DisbursementEntity(LoanEntityV2 loan, BigDecimal disbursedAmount, LocalDate disbursementDate, 
                             DisbursementMode mode, String beneficiaryAccount, String referenceNumber) {
        this.loan = loan;
        this.disbursedAmount = disbursedAmount;
        this.disbursementDate = disbursementDate;
        this.mode = mode;
        this.beneficiaryAccount = beneficiaryAccount;
        this.referenceNumber = referenceNumber;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getDisbursementId() { return disbursementId; }
    public void setDisbursementId(Long disbursementId) { this.disbursementId = disbursementId; }
    
    public LoanEntityV2 getLoan() { return loan; }
    public void setLoan(LoanEntityV2 loan) { this.loan = loan; }
    
    public BigDecimal getDisbursedAmount() { return disbursedAmount; }
    public void setDisbursedAmount(BigDecimal disbursedAmount) { this.disbursedAmount = disbursedAmount; }
    
    public LocalDate getDisbursementDate() { return disbursementDate; }
    public void setDisbursementDate(LocalDate disbursementDate) { this.disbursementDate = disbursementDate; }
    
    public DisbursementMode getMode() { return mode; }
    public void setMode(DisbursementMode mode) { this.mode = mode; }
    
    public BigDecimal getCumulativeBalance() { return cumulativeBalance; }
    public void setCumulativeBalance(BigDecimal cumulativeBalance) { this.cumulativeBalance = cumulativeBalance; }
    
    public String getBeneficiaryAccount() { return beneficiaryAccount; }
    public void setBeneficiaryAccount(String beneficiaryAccount) { this.beneficiaryAccount = beneficiaryAccount; }
    
    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    // Additional fields and methods for compatibility
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "updated_by", length = 100)
    private String updatedBy;
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    
    public Boolean getIsActual() { return isActual; }
    public void setIsActual(Boolean isActual) { this.isActual = isActual; }
    
    // Alias methods for service compatibility
    public BigDecimal getAmount() { return disbursedAmount; }
    public void setAmount(BigDecimal amount) { this.disbursedAmount = amount; }
    
    public String getDescription() { return remarks; }
    public void setDescription(String description) { this.remarks = description; }
}

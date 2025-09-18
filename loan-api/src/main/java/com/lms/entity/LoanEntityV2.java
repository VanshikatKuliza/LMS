package com.lms.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;

@Entity
@Table(name = "loans")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class LoanEntityV2 {
    
    @Id
    @Column(name = "loan_id", length = 20)
    private String loanId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @JsonManagedReference
    private CustomerEntity customer;
    
    @Column(name = "sanction_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal sanctionAmount;
    
    @Column(name = "sanctioned_date", nullable = false)
    private LocalDate sanctionedDate;
    
    @Column(name = "tenure_months", nullable = false)
    private Integer tenureMonths;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "loan_type", nullable = false)
    private LoanType loanType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "compounding_frequency", nullable = false)
    private CompoundingFrequency compoundingFrequency = CompoundingFrequency.MONTHLY;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status = LoanStatus.ACTIVE;
    
    @Column(name = "total_disbursed", precision = 15, scale = 2)
    private BigDecimal totalDisbursed = BigDecimal.ZERO;
    
    @Column(name = "outstanding_principal", precision = 15, scale = 2)
    private BigDecimal outstandingPrincipal = BigDecimal.ZERO;
    
    @Column(name = "total_interest_paid", precision = 15, scale = 2)
    private BigDecimal totalInterestPaid = BigDecimal.ZERO;
    
    @Column(name = "total_charges", precision = 15, scale = 2)
    private BigDecimal totalCharges = BigDecimal.ZERO;
    
    @Column(name = "maturity_date")
    private LocalDate maturityDate;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Column(name = "updated_by", length = 100)
    private String updatedBy;
    
    @OneToMany(mappedBy = "loan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"loan"})
    private Set<DisbursementEntity> disbursements = new HashSet<>();
    
    @OneToMany(mappedBy = "loan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"loan"})
    private Set<RatePhaseEntityV2> ratePhases = new HashSet<>();
    
    @OneToMany(mappedBy = "loan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"loan"})
    private Set<LoanChargeEntity> charges = new HashSet<>();
    
    @OneToMany(mappedBy = "loan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"loan"})
    private List<LoanEventHistoryEntity> eventHistory = new ArrayList<>();
    
    // Enums
    public enum LoanType {
        FIXED_TENURE, FIXED_EMI, BULLET_REPAYMENT, STEP_UP_EMI, STEP_DOWN_EMI
    }
    
    public enum CompoundingFrequency {
        DAILY, MONTHLY, QUARTERLY, ANNUALLY
    }
    
    public enum LoanStatus {
        ACTIVE, CLOSED, DEFAULTED, FORECLOSED
    }
    
    // Constructors
    public LoanEntityV2() {}
    
    public LoanEntityV2(String loanId, CustomerEntity customer, BigDecimal sanctionAmount, 
                       LocalDate sanctionedDate, Integer tenureMonths, LoanType loanType) {
        this.loanId = loanId;
        this.customer = customer;
        this.sanctionAmount = sanctionAmount;
        this.sanctionedDate = sanctionedDate;
        this.tenureMonths = tenureMonths;
        this.loanType = loanType;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.maturityDate = sanctionedDate.plusMonths(tenureMonths);
    }
    
    // Getters and Setters
    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }
    
    public CustomerEntity getCustomer() { return customer; }
    public void setCustomer(CustomerEntity customer) { this.customer = customer; }
    
    public BigDecimal getSanctionAmount() { return sanctionAmount; }
    public void setSanctionAmount(BigDecimal sanctionAmount) { this.sanctionAmount = sanctionAmount; }
    
    public LocalDate getSanctionedDate() { return sanctionedDate; }
    public void setSanctionedDate(LocalDate sanctionedDate) { this.sanctionedDate = sanctionedDate; }
    
    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }
    
    public LoanType getLoanType() { return loanType; }
    public void setLoanType(LoanType loanType) { this.loanType = loanType; }
    
    public CompoundingFrequency getCompoundingFrequency() { return compoundingFrequency; }
    public void setCompoundingFrequency(CompoundingFrequency compoundingFrequency) { 
        this.compoundingFrequency = compoundingFrequency; 
    }
    
    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }
    
    public BigDecimal getTotalDisbursed() { return totalDisbursed; }
    public void setTotalDisbursed(BigDecimal totalDisbursed) { this.totalDisbursed = totalDisbursed; }
    
    public BigDecimal getOutstandingPrincipal() { return outstandingPrincipal; }
    public void setOutstandingPrincipal(BigDecimal outstandingPrincipal) { 
        this.outstandingPrincipal = outstandingPrincipal; 
    }
    
    public BigDecimal getTotalInterestPaid() { return totalInterestPaid; }
    public void setTotalInterestPaid(BigDecimal totalInterestPaid) { 
        this.totalInterestPaid = totalInterestPaid; 
    }
    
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
    
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    
    public Set<DisbursementEntity> getDisbursements() { return disbursements; }
    public void setDisbursements(Set<DisbursementEntity> disbursements) { this.disbursements = disbursements; }
    
    public Set<RatePhaseEntityV2> getRatePhases() { return ratePhases; }
    public void setRatePhases(Set<RatePhaseEntityV2> ratePhases) { this.ratePhases = ratePhases; }
    
    public Set<LoanChargeEntity> getCharges() { return charges; }
    public void setCharges(Set<LoanChargeEntity> charges) { this.charges = charges; }
    
    public List<LoanEventHistoryEntity> getEventHistory() { return eventHistory; }
    public void setEventHistory(List<LoanEventHistoryEntity> eventHistory) { this.eventHistory = eventHistory; }
}

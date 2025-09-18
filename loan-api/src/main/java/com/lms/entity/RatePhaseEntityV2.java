package com.lms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "rate_phases")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class RatePhaseEntityV2 {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rate_phase_id")
    private Long ratePhaseId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    @JsonIgnoreProperties({"ratePhases", "disbursements", "charges", "eventHistory"})
    private LoanEntityV2 loan;
    
    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;
    
    @Column(name = "effective_to")
    private LocalDate effectiveTo;
    
    @Column(length = 50)
    private String benchmark;
    
    @Column(name = "benchmark_rate", precision = 8, scale = 4)
    private BigDecimal benchmarkRate;
    
    @Column(precision = 8, scale = 4)
    private BigDecimal spread;
    
    @Column(name = "final_rate", precision = 8, scale = 4, nullable = false)
    private BigDecimal finalRate;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "compounding_basis", nullable = false)
    private CompoundingBasis compoundingBasis = CompoundingBasis.MONTHLY;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    // Moratorium fields
    @Column(name = "moratorium_months")
    private Integer moratoriumMonths = 0;
    
    @Column(name = "moratorium_type")
    private Integer moratoriumType = 0;
    
    @Column(name = "partial_emi", precision = 15, scale = 2)
    private BigDecimal partialEmi = BigDecimal.ZERO;
    
    // Loan type for this rate phase (Fixed Tenure or Fixed EMI)
    @Enumerated(EnumType.STRING)
    @Column(name = "loan_type")
    private LoanType loanType = LoanType.FIXED_TENURE;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    public enum CompoundingBasis {
        DAILY, MONTHLY, QUARTERLY, ANNUALLY
    }
    
    public enum LoanType {
        FIXED_TENURE, FIXED_EMI
    }
    
    // Constructors
    public RatePhaseEntityV2() {}
    
    public RatePhaseEntityV2(LoanEntityV2 loan, LocalDate effectiveFrom, String benchmark, 
                            BigDecimal benchmarkRate, BigDecimal spread, BigDecimal finalRate) {
        this.loan = loan;
        this.effectiveFrom = effectiveFrom;
        this.benchmark = benchmark;
        this.benchmarkRate = benchmarkRate;
        this.spread = spread;
        this.finalRate = finalRate;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getRatePhaseId() { return ratePhaseId; }
    public void setRatePhaseId(Long ratePhaseId) { this.ratePhaseId = ratePhaseId; }
    
    public LoanEntityV2 getLoan() { return loan; }
    public void setLoan(LoanEntityV2 loan) { this.loan = loan; }
    
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    
    public LocalDate getEffectiveTo() { return effectiveTo; }
    public void setEffectiveTo(LocalDate effectiveTo) { this.effectiveTo = effectiveTo; }
    
    public String getBenchmark() { return benchmark; }
    public void setBenchmark(String benchmark) { this.benchmark = benchmark; }
    
    public BigDecimal getBenchmarkRate() { return benchmarkRate; }
    public void setBenchmarkRate(BigDecimal benchmarkRate) { this.benchmarkRate = benchmarkRate; }
    
    public BigDecimal getSpread() { return spread; }
    public void setSpread(BigDecimal spread) { this.spread = spread; }
    
    public BigDecimal getFinalRate() { return finalRate; }
    public void setFinalRate(BigDecimal finalRate) { this.finalRate = finalRate; }
    
    public CompoundingBasis getCompoundingBasis() { return compoundingBasis; }
    public void setCompoundingBasis(CompoundingBasis compoundingBasis) { this.compoundingBasis = compoundingBasis; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    // Additional fields for compatibility
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    // Alias methods for compatibility with RatePhaseRequest
    public LocalDate getEffectiveDate() { return effectiveFrom; }
    public void setEffectiveDate(LocalDate effectiveDate) { this.effectiveFrom = effectiveDate; }
    
    public String getUpdatedBy() { return createdBy; }
    public void setUpdatedBy(String updatedBy) { this.createdBy = updatedBy; }
    
    // Moratorium getters and setters
    public Integer getMoratoriumMonths() { return moratoriumMonths; }
    public void setMoratoriumMonths(Integer moratoriumMonths) { this.moratoriumMonths = moratoriumMonths; }
    
    public Integer getMoratoriumType() { return moratoriumType; }
    public void setMoratoriumType(Integer moratoriumType) { this.moratoriumType = moratoriumType; }
    
    public BigDecimal getPartialEmi() { return partialEmi; }
    public void setPartialEmi(BigDecimal partialEmi) { this.partialEmi = partialEmi; }
    
    public LoanType getLoanType() { return loanType; }
    public void setLoanType(LoanType loanType) { this.loanType = loanType; }
}

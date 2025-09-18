package com.lms.dto;

import com.lms.entity.LoanEntityV2;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class LoanRequestV2 {
    
    @NotBlank(message = "Customer ID is required")
    private String customerId;
    
    @NotNull(message = "Sanction amount is required")
    @DecimalMin(value = "1000.00", message = "Sanction amount must be at least 1000")
    private BigDecimal sanctionAmount;
    
    @NotNull(message = "Sanctioned date is required")
    private LocalDate sanctionedDate;
    
    @NotNull(message = "Tenure is required")
    @Min(value = 1, message = "Tenure must be at least 1 month")
    @Max(value = 360, message = "Tenure cannot exceed 360 months")
    private Integer tenureMonths;
    
    @NotNull(message = "Loan type is required")
    private LoanEntityV2.LoanType loanType;
    
    private LoanEntityV2.CompoundingFrequency compoundingFrequency = LoanEntityV2.CompoundingFrequency.MONTHLY;
    
    // Initial rate phase details
    @NotNull(message = "Initial rate is required")
    @DecimalMin(value = "0.01", message = "Rate must be positive")
    @DecimalMax(value = "50.00", message = "Rate cannot exceed 50%")
    private BigDecimal initialRate;
    
    private String benchmark;
    private BigDecimal benchmarkRate;
    private BigDecimal spread;
    
    private String createdBy;
    
    // Constructors
    public LoanRequestV2() {}
    
    public LoanRequestV2(String customerId, BigDecimal sanctionAmount, LocalDate sanctionedDate, 
                        Integer tenureMonths, LoanEntityV2.LoanType loanType, BigDecimal initialRate) {
        this.customerId = customerId;
        this.sanctionAmount = sanctionAmount;
        this.sanctionedDate = sanctionedDate;
        this.tenureMonths = tenureMonths;
        this.loanType = loanType;
        this.initialRate = initialRate;
    }
    
    // Getters and Setters
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    
    public BigDecimal getSanctionAmount() { return sanctionAmount; }
    public void setSanctionAmount(BigDecimal sanctionAmount) { this.sanctionAmount = sanctionAmount; }
    
    public LocalDate getSanctionedDate() { return sanctionedDate; }
    public void setSanctionedDate(LocalDate sanctionedDate) { this.sanctionedDate = sanctionedDate; }
    
    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }
    
    public LoanEntityV2.LoanType getLoanType() { return loanType; }
    public void setLoanType(LoanEntityV2.LoanType loanType) { this.loanType = loanType; }
    
    public LoanEntityV2.CompoundingFrequency getCompoundingFrequency() { return compoundingFrequency; }
    public void setCompoundingFrequency(LoanEntityV2.CompoundingFrequency compoundingFrequency) { 
        this.compoundingFrequency = compoundingFrequency; 
    }
    
    public BigDecimal getInitialRate() { return initialRate; }
    public void setInitialRate(BigDecimal initialRate) { this.initialRate = initialRate; }
    
    public String getBenchmark() { return benchmark; }
    public void setBenchmark(String benchmark) { this.benchmark = benchmark; }
    
    public BigDecimal getBenchmarkRate() { return benchmarkRate; }
    public void setBenchmarkRate(BigDecimal benchmarkRate) { this.benchmarkRate = benchmarkRate; }
    
    public BigDecimal getSpread() { return spread; }
    public void setSpread(BigDecimal spread) { this.spread = spread; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}

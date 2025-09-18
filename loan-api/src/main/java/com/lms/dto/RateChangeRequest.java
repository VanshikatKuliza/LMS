package com.lms.dto;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RateChangeRequest {
    
    @NotNull(message = "Effective from date is required")
    private LocalDate effectiveFrom;
    
    @NotNull(message = "Final rate is required")
    @DecimalMin(value = "0.01", message = "Rate must be positive")
    @DecimalMax(value = "50.00", message = "Rate cannot exceed 50%")
    private BigDecimal finalRate;
    
    private String benchmark;
    
    @DecimalMin(value = "0.00", message = "Benchmark rate cannot be negative")
    private BigDecimal benchmarkRate;
    
    @DecimalMin(value = "0.00", message = "Spread cannot be negative")
    private BigDecimal spread;
    
    private String createdBy;
    private String remarks;
    
    // Loan type for this rate change (Fixed Tenure or Fixed EMI)
    private String loanType = "FIXED_TENURE";
    
    // Constructors
    public RateChangeRequest() {}
    
    public RateChangeRequest(LocalDate effectiveFrom, BigDecimal finalRate) {
        this.effectiveFrom = effectiveFrom;
        this.finalRate = finalRate;
    }
    
    // Getters and Setters
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    
    public BigDecimal getFinalRate() { return finalRate; }
    public void setFinalRate(BigDecimal finalRate) { this.finalRate = finalRate; }
    
    public String getBenchmark() { return benchmark; }
    public void setBenchmark(String benchmark) { this.benchmark = benchmark; }
    
    public BigDecimal getBenchmarkRate() { return benchmarkRate; }
    public void setBenchmarkRate(BigDecimal benchmarkRate) { this.benchmarkRate = benchmarkRate; }
    
    public BigDecimal getSpread() { return spread; }
    public void setSpread(BigDecimal spread) { this.spread = spread; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    
    public String getLoanType() { return loanType; }
    public void setLoanType(String loanType) { this.loanType = loanType; }
    
    // Alias methods for compatibility with RatePhaseRequest
    public LocalDate getEffectiveDate() { return effectiveFrom; }
}

package com.lms.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class RatePhaseRequest {
    @NotNull
    @Min(1)
    private Integer months;
    
    @NotNull
    @Min(0)
    private Double annualRate;
    
    @Min(0)
    private Integer moratoriumMonths = 0;
    
    @Min(0)
    private Integer moratoriumType = 0;
    
    @Min(0)
    private Double partialEMI = 0.0;
    
    private Boolean disbursed = false;
    
    @Min(0)
    private Double disbursedAmount = 0.0;
    
    private Boolean finalDisbursement = false;
    
    @Min(1)
    private Integer disbursalDay = 1;
    
    @Min(1)
    private Integer disbursalMonth = 1;
    
    @Min(1900)
    private Integer disbursalYear = 2024;

    // Default constructor
    public RatePhaseRequest() {}

    // Getters and Setters
    public Integer getMonths() { return months; }
    public void setMonths(Integer months) { this.months = months; }

    public Double getAnnualRate() { return annualRate; }
    public void setAnnualRate(Double annualRate) { this.annualRate = annualRate; }

    public Integer getMoratoriumMonths() { return moratoriumMonths; }
    public void setMoratoriumMonths(Integer moratoriumMonths) { this.moratoriumMonths = moratoriumMonths; }

    public Integer getMoratoriumType() { return moratoriumType; }
    public void setMoratoriumType(Integer moratoriumType) { this.moratoriumType = moratoriumType; }

    public Double getPartialEMI() { return partialEMI; }
    public void setPartialEMI(Double partialEMI) { this.partialEMI = partialEMI; }

    public Boolean getDisbursed() { return disbursed; }
    public void setDisbursed(Boolean disbursed) { this.disbursed = disbursed; }

    public Double getDisbursedAmount() { return disbursedAmount; }
    public void setDisbursedAmount(Double disbursedAmount) { this.disbursedAmount = disbursedAmount; }

    public Boolean getFinalDisbursement() { return finalDisbursement; }
    public void setFinalDisbursement(Boolean finalDisbursement) { this.finalDisbursement = finalDisbursement; }

    public Integer getDisbursalDay() { return disbursalDay; }
    public void setDisbursalDay(Integer disbursalDay) { this.disbursalDay = disbursalDay; }

    public Integer getDisbursalMonth() { return disbursalMonth; }
    public void setDisbursalMonth(Integer disbursalMonth) { this.disbursalMonth = disbursalMonth; }

    public Integer getDisbursalYear() { return disbursalYear; }
    public void setDisbursalYear(Integer disbursalYear) { this.disbursalYear = disbursalYear; }

    // Additional methods required by services
    public String getLoanId() { return null; } // Not applicable for rate phase requests
    public String getEffectiveFrom() { return null; } // Use disbursal date instead
    public String getBenchmark() { return "FIXED"; } // Default benchmark
    public Double getBenchmarkRate() { return 0.0; } // Default benchmark rate
    public Double getSpread() { return annualRate; } // Use annual rate as spread
    public Double getFinalRate() { return annualRate; } // Final rate is annual rate
    public String getCreatedBy() { return "system"; } // Default created by
}

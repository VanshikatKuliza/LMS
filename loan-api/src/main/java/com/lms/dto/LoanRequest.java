package com.lms.dto;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

public class LoanRequest {
    @NotNull
    @Min(1)
    private Double principal;
    
    @NotNull
    @Min(1)
    private Integer tenure;
    
    @NotNull
    @Min(1900)
    private Integer startYear;
    
    @NotNull
    @Min(1)
    private Integer startMonth;
    
    @NotNull
    @Min(1)
    private Integer startDay;
    
    private String compoundingFrequency = "DAILY"; // DAILY, MONTHLY, QUARTERLY, ANNUALLY
    
    @Min(1)
    private Integer option = 1; // 1 = Fixed Tenure, 2 = Fixed EMI
    
    @Valid
    @Size(min = 1)
    private List<RatePhaseRequest> ratePhases;
    
    @Valid
    private List<DisbursalScheduleRequest> disbursalSchedule;

    // Default constructor
    public LoanRequest() {}

    // Getters and Setters
    public Double getPrincipal() { return principal; }
    public void setPrincipal(Double principal) { this.principal = principal; }

    public Integer getTenure() { return tenure; }
    public void setTenure(Integer tenure) { this.tenure = tenure; }

    public Integer getStartYear() { return startYear; }
    public void setStartYear(Integer startYear) { this.startYear = startYear; }

    public Integer getStartMonth() { return startMonth; }
    public void setStartMonth(Integer startMonth) { this.startMonth = startMonth; }

    public Integer getStartDay() { return startDay; }
    public void setStartDay(Integer startDay) { this.startDay = startDay; }

    public String getCompoundingFrequency() { return compoundingFrequency; }
    public void setCompoundingFrequency(String compoundingFrequency) { this.compoundingFrequency = compoundingFrequency; }

    public Integer getOption() { return option; }
    public void setOption(Integer option) { this.option = option; }

    public List<RatePhaseRequest> getRatePhases() { return ratePhases; }
    public void setRatePhases(List<RatePhaseRequest> ratePhases) { this.ratePhases = ratePhases; }

    public List<DisbursalScheduleRequest> getDisbursalSchedule() { return disbursalSchedule; }
    public void setDisbursalSchedule(List<DisbursalScheduleRequest> disbursalSchedule) { this.disbursalSchedule = disbursalSchedule; }
}

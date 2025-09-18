package com.lms.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class DisbursalScheduleRequest {
    @NotNull
    private String id;
    
    @NotNull
    @Min(0)
    private Double amount;
    
    @NotNull
    @Min(1)
    private Integer disbursalDay;
    
    @NotNull
    @Min(1)
    private Integer disbursalMonth;
    
    @NotNull
    @Min(1900)
    private Integer disbursalYear;
    
    private String description;

    // Default constructor
    public DisbursalScheduleRequest() {}

    // Constructor
    public DisbursalScheduleRequest(String id, Double amount, Integer disbursalDay, 
                                  Integer disbursalMonth, Integer disbursalYear, String description) {
        this.id = id;
        this.amount = amount;
        this.disbursalDay = disbursalDay;
        this.disbursalMonth = disbursalMonth;
        this.disbursalYear = disbursalYear;
        this.description = description;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Integer getDisbursalDay() { return disbursalDay; }
    public void setDisbursalDay(Integer disbursalDay) { this.disbursalDay = disbursalDay; }

    public Integer getDisbursalMonth() { return disbursalMonth; }
    public void setDisbursalMonth(Integer disbursalMonth) { this.disbursalMonth = disbursalMonth; }

    public Integer getDisbursalYear() { return disbursalYear; }
    public void setDisbursalYear(Integer disbursalYear) { this.disbursalYear = disbursalYear; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

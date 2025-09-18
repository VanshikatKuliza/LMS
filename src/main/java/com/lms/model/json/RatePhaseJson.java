package com.lms.model.json;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JSON model class for rate phases
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RatePhaseJson {
    @JsonProperty("months")
    private int months;
    
    @JsonProperty("annualRate")
    private double annualRate;
    
    @JsonProperty("moratoriumMonths")
    private Integer moratoriumMonths; // Optional
    
    @JsonProperty("moratoriumType")
    private Integer moratoriumType; // Optional
    
    @JsonProperty("partialEMI")
    private Double partialEMI; // Optional
    
    @JsonProperty("disbursed")
    private Boolean disbursed; // Optional - whether this phase has disbursement
    
    @JsonProperty("disbursedAmount")
    private Double disbursedAmount; // Optional - amount disbursed in this phase
    
    @JsonProperty("finalDisbursement")
    private Boolean finalDisbursement; // Optional - whether this is the final disbursement
    
    @JsonProperty("disbursalDay")
    private Integer disbursalDay; // Optional - day of disbursal (1-31)
    
    @JsonProperty("disbursalMonth")
    private Integer disbursalMonth; // Optional - month of disbursal (1-12)
    
    @JsonProperty("disbursalYear")
    private Integer disbursalYear; // Optional - year of disbursal
    
    @JsonProperty("moratorium")
    private MoratoriumJson moratorium; // Optional nested moratorium object
    
    // Default constructor for Jackson
    public RatePhaseJson() {}
    
    // Inner class for nested moratorium structure
    public static class MoratoriumJson {
        @JsonProperty("months")
        private Integer months;
        
        @JsonProperty("type")
        private Integer type;
        
        @JsonProperty("amount")
        private Double amount;
        
        public Integer getMonths() { return months; }
        public void setMonths(Integer months) { this.months = months; }
        
        public Integer getType() { return type; }
        public void setType(Integer type) { this.type = type; }
        
        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
    }
    
    // Getters and setters
    public int getMonths() {
        return months;
    }
    
    public void setMonths(int months) {
        this.months = months;
    }
    
    public double getAnnualRate() {
        return annualRate;
    }
    
    public void setAnnualRate(double annualRate) {
        this.annualRate = annualRate;
    }
    
    public Integer getMoratoriumMonths() {
        if (moratoriumMonths != null) {
            return moratoriumMonths;
        }
        if (moratorium != null && moratorium.getMonths() != null) {
            return moratorium.getMonths();
        }
        return 0;
    }
    
    public void setMoratoriumMonths(Integer moratoriumMonths) {
        this.moratoriumMonths = moratoriumMonths;
    }
    
    public Integer getMoratoriumType() {
        if (moratoriumType != null) {
            return moratoriumType;
        }
        if (moratorium != null && moratorium.getType() != null) {
            return moratorium.getType();
        }
        return 0;
    }
    
    public void setMoratoriumType(Integer moratoriumType) {
        this.moratoriumType = moratoriumType;
    }
    
    public Double getPartialEMI() {
        return partialEMI != null ? partialEMI : 0.0;
    }
    
    public void setPartialEMI(Double partialEMI) {
        this.partialEMI = partialEMI;
    }
    
    public Boolean getDisbursed() {
        return disbursed != null ? disbursed : false;
    }
    
    public void setDisbursed(Boolean disbursed) {
        this.disbursed = disbursed;
    }
    
    public Double getDisbursedAmount() {
        return disbursedAmount != null ? disbursedAmount : 0.0;
    }
    
    public void setDisbursedAmount(Double disbursedAmount) {
        this.disbursedAmount = disbursedAmount;
    }
    
    public Boolean getFinalDisbursement() {
        return finalDisbursement != null ? finalDisbursement : false;
    }
    
    public void setFinalDisbursement(Boolean finalDisbursement) {
        this.finalDisbursement = finalDisbursement;
    }
    
    public Integer getDisbursalDay() {
        return disbursalDay != null ? disbursalDay : 0;
    }
    
    public void setDisbursalDay(Integer disbursalDay) {
        this.disbursalDay = disbursalDay;
    }
    
    public Integer getDisbursalMonth() {
        return disbursalMonth != null ? disbursalMonth : 0;
    }
    
    public void setDisbursalMonth(Integer disbursalMonth) {
        this.disbursalMonth = disbursalMonth;
    }
    
    public Integer getDisbursalYear() {
        return disbursalYear != null ? disbursalYear : 0;
    }
    
    public void setDisbursalYear(Integer disbursalYear) {
        this.disbursalYear = disbursalYear;
    }
}

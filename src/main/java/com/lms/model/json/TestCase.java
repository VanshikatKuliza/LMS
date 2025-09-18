package com.lms.model.json;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * JSON model class for test cases
 */
public class TestCase {
    @JsonProperty("testName")
    private String testName;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("loanType")
    private String loanType;
    
    @JsonProperty("principal")
    private double principal;
    
    @JsonProperty("totalMonths")
    private int totalMonths;
    
    @JsonProperty("startYear")
    private int startYear;
    
    @JsonProperty("startMonth")
    private int startMonth;
    
    @JsonProperty("compoundingFrequency")
    private String compoundingFrequency = "DAILY";
    
    @JsonProperty("balloonPct")
    private Double balloonPct; // Optional for balloon loans
    
    @JsonProperty("balloonPercentage") 
    private Double balloonPercentage; // Alternative field name
    
    @JsonProperty("option")
    private Integer option; // Optional for EMI loans
    
    @JsonProperty("ratePhases")
    private List<RatePhaseJson> ratePhases;
    
    @JsonProperty("expectedResults")
    private ExpectedResults expectedResults;
    
    // Default constructor for Jackson
    public TestCase() {}
    
    // Getters and setters
    public String getTestName() {
        return testName;
    }
    
    public void setTestName(String testName) {
        this.testName = testName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getLoanType() {
        return loanType;
    }
    
    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }
    
    public double getPrincipal() {
        return principal;
    }
    
    public void setPrincipal(double principal) {
        this.principal = principal;
    }
    
    public int getTotalMonths() {
        return totalMonths;
    }
    
    public void setTotalMonths(int totalMonths) {
        this.totalMonths = totalMonths;
    }
    
    public int getStartYear() {
        return startYear;
    }
    
    public void setStartYear(int startYear) {
        this.startYear = startYear;
    }
    
    public int getStartMonth() {
        return startMonth;
    }
    
    public void setStartMonth(int startMonth) {
        this.startMonth = startMonth;
    }
    
    public Double getBalloonPct() {
        // Return balloonPercentage if balloonPct is null
        return balloonPct != null ? balloonPct : balloonPercentage;
    }
    
    public void setBalloonPct(Double balloonPct) {
        this.balloonPct = balloonPct;
    }
    
    public Double getBalloonPercentage() {
        return balloonPercentage;
    }
    
    public void setBalloonPercentage(Double balloonPercentage) {
        this.balloonPercentage = balloonPercentage;
    }
    
    public Integer getOption() {
        return option;
    }
    
    public void setOption(int option) {
        this.option = option;
    }
    
    public String getCompoundingFrequency() {
        return compoundingFrequency;
    }
    
    public void setCompoundingFrequency(String compoundingFrequency) {
        this.compoundingFrequency = compoundingFrequency != null ? compoundingFrequency : "DAILY";
    }
    
    public List<RatePhaseJson> getRatePhases() {
        return ratePhases;
    }
    
    public void setRatePhases(List<RatePhaseJson> ratePhases) {
        this.ratePhases = ratePhases;
    }
    
    public ExpectedResults getExpectedResults() {
        return expectedResults;
    }
    
    public void setExpectedResults(ExpectedResults expectedResults) {
        this.expectedResults = expectedResults;
    }
}

package com.lms.model.json;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JSON model class for expected test results
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExpectedResults {
    @JsonProperty("scheduleSize")
    private Integer scheduleSize;
    
    @JsonProperty("finalPaymentGreaterThanPrincipal")
    private Boolean finalPaymentGreaterThanPrincipal;
    
    @JsonProperty("allEmiPaymentsZero")
    private Boolean allEmiPaymentsZero;
    
    @JsonProperty("balanceIncreases")
    private Boolean balanceIncreases;
    
    @JsonProperty("finalBulletPayment")
    private ValueWithTolerance finalBulletPayment;
    
    @JsonProperty("totalInterest")
    private ValueWithTolerance totalInterest;
    
    @JsonProperty("totalPrincipal")
    private ValueWithTolerance totalPrincipal;
    
    @JsonProperty("totalAmount")
    private ValueWithTolerance totalAmount;
    
    @JsonProperty("balloonPayment")
    private ValueWithTolerance balloonPayment;
    
    // Default constructor for Jackson
    public ExpectedResults() {}
    
    // Getters and setters
    public Integer getScheduleSize() {
        return scheduleSize;
    }
    
    public void setScheduleSize(Integer scheduleSize) {
        this.scheduleSize = scheduleSize;
    }
    
    public Boolean getFinalPaymentGreaterThanPrincipal() {
        return finalPaymentGreaterThanPrincipal;
    }
    
    public void setFinalPaymentGreaterThanPrincipal(Boolean finalPaymentGreaterThanPrincipal) {
        this.finalPaymentGreaterThanPrincipal = finalPaymentGreaterThanPrincipal;
    }
    
    public Boolean getAllEmiPaymentsZero() {
        return allEmiPaymentsZero;
    }
    
    public void setAllEmiPaymentsZero(Boolean allEmiPaymentsZero) {
        this.allEmiPaymentsZero = allEmiPaymentsZero;
    }
    
    public Boolean getBalanceIncreases() {
        return balanceIncreases;
    }
    
    public void setBalanceIncreases(Boolean balanceIncreases) {
        this.balanceIncreases = balanceIncreases;
    }
    
    public ValueWithTolerance getFinalBulletPayment() {
        return finalBulletPayment;
    }
    
    public void setFinalBulletPayment(ValueWithTolerance finalBulletPayment) {
        this.finalBulletPayment = finalBulletPayment;
    }
    
    public ValueWithTolerance getTotalInterest() {
        return totalInterest;
    }
    
    public void setTotalInterest(ValueWithTolerance totalInterest) {
        this.totalInterest = totalInterest;
    }
    
    public ValueWithTolerance getTotalPrincipal() {
        return totalPrincipal;
    }
    
    public void setTotalPrincipal(ValueWithTolerance totalPrincipal) {
        this.totalPrincipal = totalPrincipal;
    }
    
    public ValueWithTolerance getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(ValueWithTolerance totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public ValueWithTolerance getBalloonPayment() {
        return balloonPayment;
    }
    
    public void setBalloonPayment(ValueWithTolerance balloonPayment) {
        this.balloonPayment = balloonPayment;
    }
}

package com.lms.model.json;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JSON model class for values with tolerance for test validation
 */
public class ValueWithTolerance {
    @JsonProperty("value")
    private double value;
    
    @JsonProperty("tolerance")
    private double tolerance;
    
    // Default constructor for Jackson
    public ValueWithTolerance() {}
    
    public ValueWithTolerance(double value, double tolerance) {
        this.value = value;
        this.tolerance = tolerance;
    }
    
    // Getters and setters
    public double getValue() {
        return value;
    }
    
    public void setValue(double value) {
        this.value = value;
    }
    
    public double getTolerance() {
        return tolerance;
    }
    
    public void setTolerance(double tolerance) {
        this.tolerance = tolerance;
    }
    
    /**
     * Check if the actual value is within tolerance of expected value
     */
    public boolean isWithinTolerance(double actualValue) {
        return Math.abs(actualValue - value) <= tolerance;
    }
}

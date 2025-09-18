package com.lms.model;

/**
 * Enum representing different compounding frequencies for loan calculations.
 */
public enum CompoundingFrequency {
    DAILY(365),
    MONTHLY(12);
    
    private final int periodsPerYear;
    
    CompoundingFrequency(int periodsPerYear) {
        this.periodsPerYear = periodsPerYear;
    }
    
    public int getPeriodsPerYear() {
        return periodsPerYear;
    }
}
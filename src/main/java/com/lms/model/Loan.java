package com.lms.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract Loan class that defines common behavior for all loan types.
 */
public abstract class Loan {
    protected double principal;
    protected int totalMonths;
    protected int startYear, startMonth;
    protected List<RatePhase> phases;
    protected CompoundingFrequency compoundingFrequency;

    public Loan(double principal, int totalMonths, int startYear, int startMonth, CompoundingFrequency compoundingFrequency) {
        if (principal <= 0) {
            throw new IllegalArgumentException("Principal must be greater than zero");
        }
        if (totalMonths <= 0) {
            throw new IllegalArgumentException("Total months must be greater than zero");
        }
        if (startMonth < 1 || startMonth > 12) {
            throw new IllegalArgumentException("Start month must be between 1 and 12");
        }

        this.principal = principal;
        this.totalMonths = totalMonths;
        this.startYear = startYear;
        this.startMonth = startMonth;
        this.phases = new ArrayList<>();
        this.compoundingFrequency = compoundingFrequency != null ? compoundingFrequency : CompoundingFrequency.DAILY;
    }

    /**
     * Adds a new rate/disbursement phase to the loan.
     */
    public void addPhase(RatePhase phase) {
        if (phase == null) {
            throw new IllegalArgumentException("Phase cannot be null");
        }
        this.phases.add(phase);
    }

    /**
     * Subclasses must implement loan simulation logic.
     */
    public abstract void simulate();

    /**
     * Calculates the periodic rate factor for interest calculations,
     * based on compounding frequency.
     *
     * @param annualRate Annual interest rate in percentage (e.g., 10.0 for 10%)
     * @param daysInPeriod Number of days in the current period (for daily compounding)
     * @return The periodic rate factor (decimal)
     */
    protected double getPeriodicRate(double annualRate, int daysInPeriod) {
        double r = annualRate / 100.0; // convert % to decimal
        
        switch (compoundingFrequency) {
            case MONTHLY:
                return r / 12.0;
            case DAILY:
                double dailyRate = r / 365.0;
                return Math.pow(1 + dailyRate, daysInPeriod) - 1;
            default:
                throw new IllegalStateException("Unsupported compounding frequency: " + compoundingFrequency);
        }
    }

    /**
     * Utility method to calculate EMI for fixed tenure.
     *
     * @param balance Outstanding principal
     * @param monthlyRate Monthly interest rate (decimal)
     * @param months Remaining tenure in months
     * @return EMI amount
     */
    protected double calculateEMI(double balance, double monthlyRate, int months) {
        if (monthlyRate == 0) {
            return balance / months;
        }
        return (balance * monthlyRate) / (1 - Math.pow(1 + monthlyRate, -months));
    }

    // Getters for testing and subclass usage
    public double getPrincipal() {
        return principal;
    }

    public int getTotalMonths() {
        return totalMonths;
    }

    public int getStartYear() {
        return startYear;
    }

    public int getStartMonth() {
        return startMonth;
    }

    public List<RatePhase> getPhases() {
        return phases;
    }

    /**
     * Returns a summary of the loan after simulation.
     */
    public abstract LoanSummary getLoanSummary();
}

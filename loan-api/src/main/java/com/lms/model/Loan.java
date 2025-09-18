package com.lms.model;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public abstract class Loan {
    protected double principal;
    protected int totalMonths;
    protected int startYear;
    protected int startMonth;
    protected int startDay;
    protected CompoundingFrequency compoundingFrequency;
    protected List<RatePhase> phases;

    public Loan(double principal, int totalMonths, int startYear, int startMonth, CompoundingFrequency compoundingFrequency) {
        this.principal = principal;
        this.totalMonths = totalMonths;
        this.startYear = startYear;
        this.startMonth = startMonth;
        this.startDay = 1; // Default to 1st of month
        this.compoundingFrequency = compoundingFrequency;
        this.phases = new ArrayList<>();
    }
    
    public Loan(double principal, int totalMonths, int startYear, int startMonth, int startDay, CompoundingFrequency compoundingFrequency) {
        this.principal = principal;
        this.totalMonths = totalMonths;
        this.startYear = startYear;
        this.startMonth = startMonth;
        this.startDay = startDay;
        this.compoundingFrequency = compoundingFrequency;
        this.phases = new ArrayList<>();
    }

    public abstract void simulate();

    public void addPhase(RatePhase phase) {
        phases.add(phase);
    }

    protected double getPeriodicRate(double annualRate, int daysInMonth) {
        switch (compoundingFrequency) {
            case DAILY:
                return (annualRate / 100.0) / 365.0 * daysInMonth;
            case MONTHLY:
                return (annualRate / 100.0) / 12.0;
            case QUARTERLY:
                return (annualRate / 100.0) / 4.0;
            case ANNUALLY:
                return (annualRate / 100.0);
            default:
                return (annualRate / 100.0) / 365.0 * daysInMonth;
        }
    }

    // Getters
    public double getPrincipal() { return principal; }
    public int getTotalMonths() { return totalMonths; }
    public int getStartYear() { return startYear; }
    public int getStartMonth() { return startMonth; }
    public int getStartDay() { return startDay; }
    public CompoundingFrequency getCompoundingFrequency() { return compoundingFrequency; }
    public List<RatePhase> getPhases() { return new ArrayList<>(phases); }

    // Setters
    public void setPrincipal(double principal) { this.principal = principal; }
    public void setTotalMonths(int totalMonths) { this.totalMonths = totalMonths; }
    public void setStartYear(int startYear) { this.startYear = startYear; }
    public void setStartMonth(int startMonth) { this.startMonth = startMonth; }
    public void setStartDay(int startDay) { this.startDay = startDay; }
    public void setCompoundingFrequency(CompoundingFrequency compoundingFrequency) { this.compoundingFrequency = compoundingFrequency; }
}

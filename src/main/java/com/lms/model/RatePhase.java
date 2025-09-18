package com.lms.model;

/**
 * Represents a phase of the loan where a certain interest rate and
 * disbursement rules apply. Also supports Pre-EMI handling.
 */
public class RatePhase {
    private int months;                // Duration of this phase
    private double annualRate;         // Annual interest rate %
    private int moratoriumMonths;      // Number of months in moratorium
    private int moratoriumType;        // 0 = none, 1 = No EMI, 2 = Partial EMI, 3 = Interest-only
    private double partialEMI;         // Partial EMI amount (if applicable)

    // === NEW FIELDS FOR PRE-EMI ===
    private boolean disbursed;         // Whether disbursement happens in this phase
    private double disbursedAmount;    // Amount disbursed in this phase
    private boolean finalDisbursement; // Marks if this is the last disbursement phase
    
    // === BROKEN PERIOD INTEREST FIELDS ===
    private int disbursalDay;          // Day of month when disbursement happens (1-31)
    private int disbursalMonth;        // Month when disbursement happens (1-12) 
    private int disbursalYear;         // Year when disbursement happens

    // Base constructor (backward compatibility)
    public RatePhase(int months, double annualRate,
                     int moratoriumMonths, int moratoriumType, double partialEMI) {
        this(months, annualRate, moratoriumMonths, moratoriumType, partialEMI, false, 0.0, false);
    }

    // Constructor with disbursement info
    public RatePhase(int months, double annualRate,
                     int moratoriumMonths, int moratoriumType, double partialEMI,
                     boolean disbursed, double disbursedAmount) {
        this(months, annualRate, moratoriumMonths, moratoriumType, partialEMI, disbursed, disbursedAmount, false, 0, 0, 0);
    }

    // Full constructor with final disbursement flag
    public RatePhase(int months, double annualRate,
                     int moratoriumMonths, int moratoriumType, double partialEMI,
                     boolean disbursed, double disbursedAmount, boolean finalDisbursement) {
        this(months, annualRate, moratoriumMonths, moratoriumType, partialEMI, disbursed, disbursedAmount, finalDisbursement, 0, 0, 0);
    }

    // Full constructor with broken period interest support
    public RatePhase(int months, double annualRate,
                     int moratoriumMonths, int moratoriumType, double partialEMI,
                     boolean disbursed, double disbursedAmount, boolean finalDisbursement,
                     int disbursalDay, int disbursalMonth, int disbursalYear) {
        this.months = months;
        this.annualRate = annualRate;
        this.moratoriumMonths = moratoriumMonths;
        this.moratoriumType = moratoriumType;
        this.partialEMI = partialEMI;
        this.disbursed = disbursed;
        this.disbursedAmount = disbursedAmount;
        this.finalDisbursement = finalDisbursement;
        this.disbursalDay = disbursalDay;
        this.disbursalMonth = disbursalMonth;
        this.disbursalYear = disbursalYear;
    }

    // Getters
    public int getMonths() {
        return months;
    }

    public double getAnnualRate() {
        return annualRate;
    }

    public int getMoratoriumMonths() {
        return moratoriumMonths;
    }

    public int getMoratoriumType() {
        return moratoriumType;
    }

    public double getPartialEMI() {
        return partialEMI;
    }

    public boolean isDisbursed() {
        return disbursed;
    }

    public double getDisbursedAmount() {
        return disbursedAmount;
    }

    public boolean isFinalDisbursement() {
        return finalDisbursement;
    }

    public int getDisbursalDay() {
        return disbursalDay;
    }

    public int getDisbursalMonth() {
        return disbursalMonth;
    }

    public int getDisbursalYear() {
        return disbursalYear;
    }

    // Setters
    public void setDisbursed(boolean disbursed) {
        this.disbursed = disbursed;
    }

    public void setDisbursedAmount(double disbursedAmount) {
        this.disbursedAmount = disbursedAmount;
    }

    public void setFinalDisbursement(boolean finalDisbursement) {
        this.finalDisbursement = finalDisbursement;
    }

    public void setDisbursalDay(int disbursalDay) {
        this.disbursalDay = disbursalDay;
    }

    public void setDisbursalMonth(int disbursalMonth) {
        this.disbursalMonth = disbursalMonth;
    }

    public void setDisbursalYear(int disbursalYear) {
        this.disbursalYear = disbursalYear;
    }

    @Override
    public String toString() {
        return String.format(
            "RatePhase{months=%d, annualRate=%.2f%%, moratoriumMonths=%d, moratoriumType=%d, " +
            "partialEMI=%.2f, disbursed=%s, disbursedAmount=%.2f, finalDisbursement=%s}",
            months, annualRate, moratoriumMonths, moratoriumType,
            partialEMI, disbursed, disbursedAmount, finalDisbursement
        );
    }
}

package com.lms.model;

public class AmortizationEntry {
    private String month;
    private double openingBalance;
    private double interest;
    private double principalPayment;
    private double emiPayment;
    private double closingBalance;
    private LoanSummary loanSummary; // Store loan summary totals
    
    public AmortizationEntry(String month, double openingBalance, double interest, 
                           double principalPayment, double emiPayment, double closingBalance) {
        this.month = month;
        this.openingBalance = openingBalance;
        this.interest = interest;
        this.principalPayment = principalPayment;
        this.emiPayment = emiPayment;
        this.closingBalance = closingBalance;
        this.loanSummary = null; // Will be set later
    }

    // Constructor with loan summary
    public AmortizationEntry(String month, double openingBalance, double interest, 
                           double principalPayment, double emiPayment, double closingBalance,
                           LoanSummary loanSummary) {
        this.month = month;
        this.openingBalance = openingBalance;
        this.interest = interest;
        this.principalPayment = principalPayment;
        this.emiPayment = emiPayment;
        this.closingBalance = closingBalance;
        this.loanSummary = loanSummary;
    }

    // Getters
    public String getMonth() {
        return month;
    }

    public double getOpeningBalance() {
        return openingBalance;
    }

    public double getInterest() {
        return interest;
    }

    public double getPrincipalPayment() {
        return principalPayment;
    }

    public double getEmiPayment() {
        return emiPayment;
    }

    public double getClosingBalance() {
        return closingBalance;
    }

    public LoanSummary getLoanSummary() {
        return loanSummary;
    }

    public void setLoanSummary(LoanSummary loanSummary) {
        this.loanSummary = loanSummary;
    }

    @Override
    public String toString() {
        return String.format("AmortizationEntry{month='%s', openingBalance=%.2f, interest=%.2f, principalPayment=%.2f, emiPayment=%.2f, closingBalance=%.2f}",
                month, openingBalance, interest, principalPayment, emiPayment, closingBalance);
    }
}

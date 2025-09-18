package com.lms.model;

/**
 * Class to store loan summary totals
 */
public class LoanSummary {
    private double totalInterestPaid;
    private double totalPrincipalPaid;
    private double balloonPayment;
    private double totalAmountPaid;

    // NEW FIELDS
    private double preEmiInterestPaid;   // interest paid during pre-EMI phase
    private double regularEmiInterestPaid; // interest paid during EMI phase
    
    public LoanSummary() {
        this.totalInterestPaid = 0.0;
        this.totalPrincipalPaid = 0.0;
        this.balloonPayment = 0.0;
        this.totalAmountPaid = 0.0;
        this.preEmiInterestPaid = 0.0;
        this.regularEmiInterestPaid = 0.0;
    }
    public void reset() {
        this.totalInterestPaid = 0.0;
        this.totalPrincipalPaid = 0.0;
        this.balloonPayment = 0.0;
        this.totalAmountPaid = 0.0;
        
        // If you added Pre-EMI fields
        this.preEmiInterestPaid = 0.0;
        this.regularEmiInterestPaid = 0.0;
    }
    
    public LoanSummary(double totalInterestPaid, double totalPrincipalPaid, 
                       double balloonPayment, double totalAmountPaid,
                       double preEmiInterestPaid, double regularEmiInterestPaid) {
        this.totalInterestPaid = totalInterestPaid;
        this.totalPrincipalPaid = totalPrincipalPaid;
        this.balloonPayment = balloonPayment;
        this.totalAmountPaid = totalAmountPaid;
        this.preEmiInterestPaid = preEmiInterestPaid;
        this.regularEmiInterestPaid = regularEmiInterestPaid;
    }
    
    // Getters
    public double getTotalInterestPaid() {
        return totalInterestPaid;
    }
    
    public double getTotalPrincipalPaid() {
        return totalPrincipalPaid;
    }
    
    public double getBalloonPayment() {
        return balloonPayment;
    }
    
    public double getTotalAmountPaid() {
        return totalAmountPaid;
    }

    public double getPreEmiInterestPaid() {
        return preEmiInterestPaid;
    }

    public double getRegularEmiInterestPaid() {
        return regularEmiInterestPaid;
    }
    
    // Setters
    public void setTotalInterestPaid(double totalInterestPaid) {
        this.totalInterestPaid = totalInterestPaid;
    }
    
    public void setTotalPrincipalPaid(double totalPrincipalPaid) {
        this.totalPrincipalPaid = totalPrincipalPaid;
    }
    
    public void setBalloonPayment(double balloonPayment) {
        this.balloonPayment = balloonPayment;
    }
    
    public void setTotalAmountPaid(double totalAmountPaid) {
        this.totalAmountPaid = totalAmountPaid;
    }

    public void setPreEmiInterestPaid(double preEmiInterestPaid) {
        this.preEmiInterestPaid = preEmiInterestPaid;
    }

    public void setRegularEmiInterestPaid(double regularEmiInterestPaid) {
        this.regularEmiInterestPaid = regularEmiInterestPaid;
    }
    
    @Override
    public String toString() {
        return String.format(
            "LoanSummary{totalInterestPaid=%.2f, totalPrincipalPaid=%.2f, balloonPayment=%.2f, totalAmountPaid=%.2f, preEmiInterestPaid=%.2f, regularEmiInterestPaid=%.2f}",
            totalInterestPaid, totalPrincipalPaid, balloonPayment, totalAmountPaid,
            preEmiInterestPaid, regularEmiInterestPaid
        );
    }
}

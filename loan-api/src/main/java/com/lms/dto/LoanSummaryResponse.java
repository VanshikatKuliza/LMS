package com.lms.dto;

public class LoanSummaryResponse {
    private Double totalPrincipal;
    private Double totalInterest;
    private Double totalAmountPaid;
    private Double preEmiInterestPaid;
    private Double regularEmiInterestPaid;
    private Double balloonPayment;
    private Double apr; // Annual Percentage Rate (if calculated)

    // Default constructor
    public LoanSummaryResponse() {}

    // Constructor
    public LoanSummaryResponse(Double totalPrincipal, Double totalInterest, Double totalAmountPaid, 
                             Double preEmiInterestPaid, Double regularEmiInterestPaid, 
                             Double balloonPayment, Double apr) {
        this.totalPrincipal = totalPrincipal;
        this.totalInterest = totalInterest;
        this.totalAmountPaid = totalAmountPaid;
        this.preEmiInterestPaid = preEmiInterestPaid;
        this.regularEmiInterestPaid = regularEmiInterestPaid;
        this.balloonPayment = balloonPayment;
        this.apr = apr;
    }

    // Getters and Setters
    public Double getTotalPrincipal() { return totalPrincipal; }
    public void setTotalPrincipal(Double totalPrincipal) { this.totalPrincipal = totalPrincipal; }

    public Double getTotalInterest() { return totalInterest; }
    public void setTotalInterest(Double totalInterest) { this.totalInterest = totalInterest; }

    public Double getTotalAmountPaid() { return totalAmountPaid; }
    public void setTotalAmountPaid(Double totalAmountPaid) { this.totalAmountPaid = totalAmountPaid; }

    public Double getPreEmiInterestPaid() { return preEmiInterestPaid; }
    public void setPreEmiInterestPaid(Double preEmiInterestPaid) { this.preEmiInterestPaid = preEmiInterestPaid; }

    public Double getRegularEmiInterestPaid() { return regularEmiInterestPaid; }
    public void setRegularEmiInterestPaid(Double regularEmiInterestPaid) { this.regularEmiInterestPaid = regularEmiInterestPaid; }

    public Double getBalloonPayment() { return balloonPayment; }
    public void setBalloonPayment(Double balloonPayment) { this.balloonPayment = balloonPayment; }

    public Double getApr() { return apr; }
    public void setApr(Double apr) { this.apr = apr; }
}

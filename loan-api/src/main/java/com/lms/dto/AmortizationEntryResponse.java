package com.lms.dto;

public class AmortizationEntryResponse {
    private String month;
    private Double openingBalance;
    private Double interest;
    private Double principalPayment;
    private Double emiPayment;
    private Double closingBalance;

    // Default constructor
    public AmortizationEntryResponse() {}

    // Constructor
    public AmortizationEntryResponse(String month, Double openingBalance, Double interest, 
                                   Double principalPayment, Double emiPayment, Double closingBalance) {
        this.month = month;
        this.openingBalance = openingBalance;
        this.interest = interest;
        this.principalPayment = principalPayment;
        this.emiPayment = emiPayment;
        this.closingBalance = closingBalance;
    }

    // Getters and Setters
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public Double getOpeningBalance() { return openingBalance; }
    public void setOpeningBalance(Double openingBalance) { this.openingBalance = openingBalance; }

    public Double getInterest() { return interest; }
    public void setInterest(Double interest) { this.interest = interest; }

    public Double getPrincipalPayment() { return principalPayment; }
    public void setPrincipalPayment(Double principalPayment) { this.principalPayment = principalPayment; }

    public Double getEmiPayment() { return emiPayment; }
    public void setEmiPayment(Double emiPayment) { this.emiPayment = emiPayment; }

    public Double getClosingBalance() { return closingBalance; }
    public void setClosingBalance(Double closingBalance) { this.closingBalance = closingBalance; }
}

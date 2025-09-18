package com.lms.dto;

public class BasicLoanInfo {
    private double principalAmount;
    private int tenure;
    private String loanType;
    private String startDate;
    private String endDate;

    public BasicLoanInfo() {}

    public BasicLoanInfo(double principalAmount, int tenure, String loanType, String startDate, String endDate) {
        this.principalAmount = principalAmount;
        this.tenure = tenure;
        this.loanType = loanType;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public double getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(double principalAmount) { this.principalAmount = principalAmount; }

    public int getTenure() { return tenure; }
    public void setTenure(int tenure) { this.tenure = tenure; }

    public String getLoanType() { return loanType; }
    public void setLoanType(String loanType) { this.loanType = loanType; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
}

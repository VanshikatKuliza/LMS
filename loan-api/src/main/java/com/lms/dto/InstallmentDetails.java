package com.lms.dto;

public class InstallmentDetails {
    private double emiAmount;
    private int totalInstallments;
    private int preEmiInstallments;
    private int regularInstallments;
    private String firstEmiDate;
    private String lastEmiDate;

    public InstallmentDetails() {}

    public InstallmentDetails(double emiAmount, int totalInstallments, int preEmiInstallments, 
                             int regularInstallments, String firstEmiDate, String lastEmiDate) {
        this.emiAmount = emiAmount;
        this.totalInstallments = totalInstallments;
        this.preEmiInstallments = preEmiInstallments;
        this.regularInstallments = regularInstallments;
        this.firstEmiDate = firstEmiDate;
        this.lastEmiDate = lastEmiDate;
    }

    public double getEmiAmount() { return emiAmount; }
    public void setEmiAmount(double emiAmount) { this.emiAmount = emiAmount; }

    public int getTotalInstallments() { return totalInstallments; }
    public void setTotalInstallments(int totalInstallments) { this.totalInstallments = totalInstallments; }

    public int getPreEmiInstallments() { return preEmiInstallments; }
    public void setPreEmiInstallments(int preEmiInstallments) { this.preEmiInstallments = preEmiInstallments; }

    public int getRegularInstallments() { return regularInstallments; }
    public void setRegularInstallments(int regularInstallments) { this.regularInstallments = regularInstallments; }

    public String getFirstEmiDate() { return firstEmiDate; }
    public void setFirstEmiDate(String firstEmiDate) { this.firstEmiDate = firstEmiDate; }

    public String getLastEmiDate() { return lastEmiDate; }
    public void setLastEmiDate(String lastEmiDate) { this.lastEmiDate = lastEmiDate; }
}

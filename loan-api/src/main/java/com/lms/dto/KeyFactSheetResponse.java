package com.lms.dto;

import java.util.List;

public class KeyFactSheetResponse {
    private String loanId;
    private BasicLoanInfo basicLoanInfo;
    private InstallmentDetails installmentDetails;
    private InterestRateInfo interestRateInfo;
    private List<DisbursalInfo> disbursalSchedule;
    private FinancialSummary financialSummary;
    private List<AmortizationEntryResponse> amortizationSchedule;
    private String generatedDate;

    // Constructors
    public KeyFactSheetResponse() {}

    public KeyFactSheetResponse(String loanId, BasicLoanInfo basicLoanInfo,
                               InstallmentDetails installmentDetails,
                               InterestRateInfo interestRateInfo,
                               List<DisbursalInfo> disbursalSchedule,
                               FinancialSummary financialSummary,
                               List<AmortizationEntryResponse> amortizationSchedule,
                               String generatedDate) {
        this.loanId = loanId;
        this.basicLoanInfo = basicLoanInfo;
        this.installmentDetails = installmentDetails;
        this.interestRateInfo = interestRateInfo;
        this.disbursalSchedule = disbursalSchedule;
        this.financialSummary = financialSummary;
        this.amortizationSchedule = amortizationSchedule;
        this.generatedDate = generatedDate;
    }

    // Getters and Setters
    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public BasicLoanInfo getBasicLoanInfo() { return basicLoanInfo; }
    public void setBasicLoanInfo(BasicLoanInfo basicLoanInfo) { this.basicLoanInfo = basicLoanInfo; }

    public InstallmentDetails getInstallmentDetails() { return installmentDetails; }
    public void setInstallmentDetails(InstallmentDetails installmentDetails) { this.installmentDetails = installmentDetails; }

    public InterestRateInfo getInterestRateInfo() { return interestRateInfo; }
    public void setInterestRateInfo(InterestRateInfo interestRateInfo) { this.interestRateInfo = interestRateInfo; }

    public List<DisbursalInfo> getDisbursalSchedule() { return disbursalSchedule; }
    public void setDisbursalSchedule(List<DisbursalInfo> disbursalSchedule) { this.disbursalSchedule = disbursalSchedule; }

    public FinancialSummary getFinancialSummary() { return financialSummary; }
    public void setFinancialSummary(FinancialSummary financialSummary) { this.financialSummary = financialSummary; }

    public List<AmortizationEntryResponse> getAmortizationSchedule() { return amortizationSchedule; }
    public void setAmortizationSchedule(List<AmortizationEntryResponse> amortizationSchedule) { this.amortizationSchedule = amortizationSchedule; }

    public String getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(String generatedDate) { this.generatedDate = generatedDate; }

    // Inner classes for structured data
    public static class LoanOverview {
        private double principalAmount;
        private int tenure;
        private double interestRate;
        private String startDate;

        public LoanOverview() {}

        public LoanOverview(double principalAmount, int tenure, double interestRate, String startDate) {
            this.principalAmount = principalAmount;
            this.tenure = tenure;
            this.interestRate = interestRate;
            this.startDate = startDate;
        }

        public double getPrincipalAmount() { return principalAmount; }
        public void setPrincipalAmount(double principalAmount) { this.principalAmount = principalAmount; }

        public int getTenure() { return tenure; }
        public void setTenure(int tenure) { this.tenure = tenure; }

        public double getInterestRate() { return interestRate; }
        public void setInterestRate(double interestRate) { this.interestRate = interestRate; }

        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }
    }

    public static class FinancialSummary {
        private double totalAmountPayable;
        private double totalInterest;
        private double preEmiInterest;
        private double regularEmiInterest;
        private double effectiveAPR;

        public FinancialSummary() {}

        public FinancialSummary(double totalAmountPayable, double totalInterest, 
                               double preEmiInterest, double regularEmiInterest, double effectiveAPR) {
            this.totalAmountPayable = totalAmountPayable;
            this.totalInterest = totalInterest;
            this.preEmiInterest = preEmiInterest;
            this.regularEmiInterest = regularEmiInterest;
            this.effectiveAPR = effectiveAPR;
        }

        public double getTotalAmountPayable() { return totalAmountPayable; }
        public void setTotalAmountPayable(double totalAmountPayable) { this.totalAmountPayable = totalAmountPayable; }

        public double getTotalInterest() { return totalInterest; }
        public void setTotalInterest(double totalInterest) { this.totalInterest = totalInterest; }

        public double getPreEmiInterest() { return preEmiInterest; }
        public void setPreEmiInterest(double preEmiInterest) { this.preEmiInterest = preEmiInterest; }

        public double getRegularEmiInterest() { return regularEmiInterest; }
        public void setRegularEmiInterest(double regularEmiInterest) { this.regularEmiInterest = regularEmiInterest; }

        public double getEffectiveAPR() { return effectiveAPR; }
        public void setEffectiveAPR(double effectiveAPR) { this.effectiveAPR = effectiveAPR; }
    }

    public static class DisbursalInfo {
        private String date;
        private double amount;
        private String description;

        public DisbursalInfo() {}

        public DisbursalInfo(String date, double amount, String description) {
            this.date = date;
            this.amount = amount;
            this.description = description;
        }

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }

        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

}

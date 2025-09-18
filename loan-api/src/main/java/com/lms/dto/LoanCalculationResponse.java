package com.lms.dto;

public class LoanCalculationResponse {
    private String loanId;
    private String status;
    private String message;
    private LoanSummaryResponse summary;

    // Default constructor
    public LoanCalculationResponse() {}

    // Constructor
    public LoanCalculationResponse(String loanId, String status, String message, LoanSummaryResponse summary) {
        this.loanId = loanId;
        this.status = status;
        this.message = message;
        this.summary = summary;
    }

    // Getters and Setters
    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LoanSummaryResponse getSummary() { return summary; }
    public void setSummary(LoanSummaryResponse summary) { this.summary = summary; }
}

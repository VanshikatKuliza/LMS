package com.lms.dto;

import java.util.List;

public class DisbursementScheduleResponse {
    
    private String loanId;
    private List<DisbursementResponseDTO> actualDisbursements;
    private List<DisbursementResponseDTO> futureDisbursements;
    private DisbursementSummary summary;
    
    // Constructors
    public DisbursementScheduleResponse() {}
    
    public DisbursementScheduleResponse(String loanId, List<DisbursementResponseDTO> actualDisbursements, 
                                      List<DisbursementResponseDTO> futureDisbursements, DisbursementSummary summary) {
        this.loanId = loanId;
        this.actualDisbursements = actualDisbursements;
        this.futureDisbursements = futureDisbursements;
        this.summary = summary;
    }
    
    // Getters and Setters
    public String getLoanId() {
        return loanId;
    }
    
    public void setLoanId(String loanId) {
        this.loanId = loanId;
    }
    
    public List<DisbursementResponseDTO> getActualDisbursements() {
        return actualDisbursements;
    }
    
    public void setActualDisbursements(List<DisbursementResponseDTO> actualDisbursements) {
        this.actualDisbursements = actualDisbursements;
    }
    
    public List<DisbursementResponseDTO> getFutureDisbursements() {
        return futureDisbursements;
    }
    
    public void setFutureDisbursements(List<DisbursementResponseDTO> futureDisbursements) {
        this.futureDisbursements = futureDisbursements;
    }
    
    public DisbursementSummary getSummary() {
        return summary;
    }
    
    public void setSummary(DisbursementSummary summary) {
        this.summary = summary;
    }
    
    // Inner class for disbursement summary
    public static class DisbursementSummary {
        private java.math.BigDecimal sanctionAmount;
        private java.math.BigDecimal totalActualDisbursed;
        private java.math.BigDecimal totalFuturePlanned;
        private java.math.BigDecimal remainingAmount;
        private boolean isFullyDisbursed;
        
        public DisbursementSummary() {}
        
        public DisbursementSummary(java.math.BigDecimal sanctionAmount, java.math.BigDecimal totalActualDisbursed, 
                                 java.math.BigDecimal totalFuturePlanned, java.math.BigDecimal remainingAmount, 
                                 boolean isFullyDisbursed) {
            this.sanctionAmount = sanctionAmount;
            this.totalActualDisbursed = totalActualDisbursed;
            this.totalFuturePlanned = totalFuturePlanned;
            this.remainingAmount = remainingAmount;
            this.isFullyDisbursed = isFullyDisbursed;
        }
        
        // Getters and Setters
        public java.math.BigDecimal getSanctionAmount() { return sanctionAmount; }
        public void setSanctionAmount(java.math.BigDecimal sanctionAmount) { this.sanctionAmount = sanctionAmount; }
        
        public java.math.BigDecimal getTotalActualDisbursed() { return totalActualDisbursed; }
        public void setTotalActualDisbursed(java.math.BigDecimal totalActualDisbursed) { this.totalActualDisbursed = totalActualDisbursed; }
        
        public java.math.BigDecimal getTotalFuturePlanned() { return totalFuturePlanned; }
        public void setTotalFuturePlanned(java.math.BigDecimal totalFuturePlanned) { this.totalFuturePlanned = totalFuturePlanned; }
        
        public java.math.BigDecimal getRemainingAmount() { return remainingAmount; }
        public void setRemainingAmount(java.math.BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }
        
        public boolean isFullyDisbursed() { return isFullyDisbursed; }
        public void setFullyDisbursed(boolean fullyDisbursed) { isFullyDisbursed = fullyDisbursed; }
    }
}

package com.lms.dto;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

public class DisbursementScheduleUpdateRequest {
    
    @NotNull(message = "Future disbursements list is required")
    @Valid
    private List<FutureDisbursementRequest> futureDisbursements;
    
    @NotNull(message = "Updated by is required")
    private String updatedBy;
    
    private String remarks;
    
    // Constructors
    public DisbursementScheduleUpdateRequest() {}
    
    public DisbursementScheduleUpdateRequest(List<FutureDisbursementRequest> futureDisbursements, String updatedBy) {
        this.futureDisbursements = futureDisbursements;
        this.updatedBy = updatedBy;
    }
    
    // Getters and Setters
    public List<FutureDisbursementRequest> getFutureDisbursements() {
        return futureDisbursements;
    }
    
    public void setFutureDisbursements(List<FutureDisbursementRequest> futureDisbursements) {
        this.futureDisbursements = futureDisbursements;
    }
    
    public String getUpdatedBy() {
        return updatedBy;
    }
    
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}

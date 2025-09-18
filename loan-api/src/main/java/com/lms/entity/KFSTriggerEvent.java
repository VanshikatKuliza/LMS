package com.lms.entity;

public enum KFSTriggerEvent {
    INITIAL_SANCTION("Initial loan sanction"),
    DISBURSEMENT_CHANGE("Disbursement date or amount change"),
    RATE_CHANGE("Interest rate or benchmark change"),
    MANUAL_GENERATION("Manual KFS generation");
    
    private final String description;
    
    KFSTriggerEvent(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}

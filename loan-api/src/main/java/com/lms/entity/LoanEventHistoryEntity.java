package com.lms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_event_history")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class LoanEventHistoryEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    private LoanEntityV2 loan;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private EventType eventType;
    
    @Column(name = "event_description", columnDefinition = "TEXT")
    private String eventDescription;
    
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;
    
    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;
    
    @Column(name = "reference_id")
    private Long referenceId;
    
    @Column(name = "changed_by", nullable = false, length = 100)
    private String changedBy;
    
    @Column(name = "change_date")
    private LocalDateTime changeDate;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    @Column(name = "session_id", length = 100)
    private String sessionId;
    
    public enum EventType {
        LOAN_SANCTION, DISBURSEMENT, RATE_CHANGE, CHARGE_ADDED, 
        LOAN_STATUS_CHANGE, PAYMENT_RECEIVED, LOAN_CLOSURE
    }
    
    // Constructors
    public LoanEventHistoryEntity() {}
    
    public LoanEventHistoryEntity(LoanEntityV2 loan, EventType eventType, String eventDescription, 
                                 String newValue, String changedBy) {
        this.loan = loan;
        this.eventType = eventType;
        this.eventDescription = eventDescription;
        this.newValue = newValue;
        this.changedBy = changedBy;
        this.changeDate = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    
    public LoanEntityV2 getLoan() { return loan; }
    public void setLoan(LoanEntityV2 loan) { this.loan = loan; }
    
    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }
    
    public String getEventDescription() { return eventDescription; }
    public void setEventDescription(String eventDescription) { this.eventDescription = eventDescription; }
    
    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }
    
    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }
    
    public Long getReferenceId() { return referenceId; }
    public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }
    
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
    
    public LocalDateTime getChangeDate() { return changeDate; }
    public void setChangeDate(LocalDateTime changeDate) { this.changeDate = changeDate; }
    
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}

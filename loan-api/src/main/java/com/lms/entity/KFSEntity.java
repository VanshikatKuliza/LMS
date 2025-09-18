package com.lms.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kfs_documents")
public class KFSEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "loan_id", nullable = false)
    private String loanId;
    
    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "trigger_event", nullable = false)
    private KFSTriggerEvent triggerEvent;
    
    @Column(name = "generated_date", nullable = false)
    private LocalDateTime generatedDate;
    
    @Lob
    @Column(name = "pdf_content", nullable = false)
    private byte[] pdfContent;
    
    @Column(name = "file_name", nullable = false)
    private String fileName;
    
    @Column(name = "file_size")
    private Long fileSize;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "description")
    private String description;
    
    @Lob
    @Column(name = "loan_state_snapshot", columnDefinition = "TEXT")
    private String loanStateSnapshot; // JSON snapshot of loan state at time of generation
    
    // Constructors
    public KFSEntity() {}
    
    public KFSEntity(String loanId, Integer versionNumber, KFSTriggerEvent triggerEvent, 
                     byte[] pdfContent, String fileName, String createdBy, String description) {
        this.loanId = loanId;
        this.versionNumber = versionNumber;
        this.triggerEvent = triggerEvent;
        this.pdfContent = pdfContent;
        this.fileName = fileName;
        this.fileSize = (long) pdfContent.length;
        this.createdBy = createdBy;
        this.description = description;
        this.generatedDate = LocalDateTime.now();
    }
    
    public KFSEntity(String loanId, Integer versionNumber, KFSTriggerEvent triggerEvent, 
                     byte[] pdfContent, String fileName, String createdBy, String description, String loanStateSnapshot) {
        this(loanId, versionNumber, triggerEvent, pdfContent, fileName, createdBy, description);
        this.loanStateSnapshot = loanStateSnapshot;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getLoanId() {
        return loanId;
    }
    
    public void setLoanId(String loanId) {
        this.loanId = loanId;
    }
    
    public Integer getVersionNumber() {
        return versionNumber;
    }
    
    public void setVersionNumber(Integer versionNumber) {
        this.versionNumber = versionNumber;
    }
    
    public KFSTriggerEvent getTriggerEvent() {
        return triggerEvent;
    }
    
    public void setTriggerEvent(KFSTriggerEvent triggerEvent) {
        this.triggerEvent = triggerEvent;
    }
    
    public LocalDateTime getGeneratedDate() {
        return generatedDate;
    }
    
    public void setGeneratedDate(LocalDateTime generatedDate) {
        this.generatedDate = generatedDate;
    }
    
    public byte[] getPdfContent() {
        return pdfContent;
    }
    
    public void setPdfContent(byte[] pdfContent) {
        this.pdfContent = pdfContent;
        this.fileSize = (long) pdfContent.length;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getLoanStateSnapshot() {
        return loanStateSnapshot;
    }
    
    public void setLoanStateSnapshot(String loanStateSnapshot) {
        this.loanStateSnapshot = loanStateSnapshot;
    }
}

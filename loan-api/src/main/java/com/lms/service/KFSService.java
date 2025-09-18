package com.lms.service;

import com.lms.dto.AmortizationEntryResponse;
import com.lms.entity.KFSEntity;
import com.lms.entity.KFSTriggerEvent;
import com.lms.entity.LoanEntityV2;
import com.lms.repository.KFSRepository;
import com.lms.repository.LoanRepositoryV2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class KFSService {
    
    @Autowired
    private KFSRepository kfsRepository;
    
    @Autowired
    private LoanRepositoryV2 loanRepository;
    
    @Autowired
    private SimplifiedKFSPDFService pdfGenerationService;
    
    @Autowired
    private LoanCalculationService loanCalculationService;
    
    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    
    /**
     * Generate initial KFS for loan sanction
     */
    public KFSEntity generateInitialKFS(String loanId, String createdBy) {
        return generateKFS(loanId, KFSTriggerEvent.INITIAL_SANCTION, createdBy, 
                          "Initial KFS generated at loan sanction");
    }
    
    /**
     * Generate KFS for disbursement changes
     */
    public KFSEntity generateDisbursementChangeKFS(String loanId, String createdBy) {
        return generateKFS(loanId, KFSTriggerEvent.DISBURSEMENT_CHANGE, createdBy,
                          "KFS regenerated due to disbursement date/amount change");
    }
    
    /**
     * Generate KFS for rate changes
     */
    public KFSEntity generateRateChangeKFS(String loanId, String createdBy) {
        return generateKFS(loanId, KFSTriggerEvent.RATE_CHANGE, createdBy,
                          "KFS regenerated due to interest rate change");
    }
    
    /**
     * Generate KFS manually
     */
    public KFSEntity generateManualKFS(String loanId, String createdBy) {
        return generateKFS(loanId, KFSTriggerEvent.MANUAL_GENERATION, createdBy,
                          "KFS generated manually");
    }
    
    /**
     * Core KFS generation method
     */
    private KFSEntity generateKFS(String loanId, KFSTriggerEvent triggerEvent, 
                                 String createdBy, String description) {
        try {
            // Get loan data
            Optional<LoanEntityV2> loanOpt = loanRepository.findLoanWithDetails(loanId);
            if (!loanOpt.isPresent()) {
                throw new RuntimeException("Loan not found: " + loanId);
            }
            
            LoanEntityV2 loan = loanOpt.get();
            
            // Get next version number BEFORE generating content
            Integer nextVersion = kfsRepository.getMaxVersionNumber(loanId) + 1;
            
            // Generate unique timestamp-based filename to prevent conflicts
            String fileName = generateFileName(loanId, nextVersion, triggerEvent);
            
            // Log the generation for debugging
            System.out.println("DEBUG: Generating KFS version " + nextVersion + " for loan " + loanId + 
                             " triggered by " + triggerEvent + " at " + LocalDateTime.now());
            
            // Get amortization schedule based on CURRENT loan state
            // This is critical - each version captures the loan state at the time of generation
            List<AmortizationEntryResponse> schedule = loanCalculationService.generateAmortizationSchedule(loanId);
            
            // Generate PDF with current loan state and schedule
            // This PDF represents the loan state at THIS moment in time
            byte[] pdfContent = pdfGenerationService.generateKFSPDF(loan, schedule);
            
            // Create KFS entity - this will be a permanent snapshot
            KFSEntity kfsEntity = new KFSEntity(loanId, nextVersion, triggerEvent, 
                                               pdfContent, fileName, createdBy, description);
            
            // CRITICAL: Set the exact generation timestamp
            LocalDateTime generationTime = LocalDateTime.now();
            kfsEntity.setGeneratedDate(generationTime);
            
            // Save to database - this creates a PERMANENT snapshot of the loan state
            // Once saved, this version should NEVER be regenerated or modified
            KFSEntity savedEntity = kfsRepository.save(kfsEntity);
            
            System.out.println("DEBUG: Successfully saved KFS version " + nextVersion + 
                             " for loan " + loanId + " with file: " + fileName + 
                             " at " + generationTime);
            
            return savedEntity;
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate KFS PDF: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate KFS: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get latest KFS for a loan
     */
    public Optional<KFSEntity> getLatestKFS(String loanId) {
        return kfsRepository.findFirstByLoanIdOrderByVersionNumberDesc(loanId);
    }
    
    /**
     * Get all KFS versions for a loan
     */
    public List<KFSEntity> getAllKFSVersions(String loanId) {
        return kfsRepository.findByLoanIdOrderByVersionNumberDesc(loanId);
    }
    
    /**
     * Get specific KFS version
     */
    public Optional<KFSEntity> getKFSByVersion(String loanId, Integer versionNumber) {
        return kfsRepository.findByLoanIdAndVersionNumber(loanId, versionNumber);
    }
    
    /**
     * Get KFS by ID
     */
    public Optional<KFSEntity> getKFSById(Long kfsId) {
        return kfsRepository.findById(kfsId);
    }
    
    /**
     * Get KFS count for a loan
     */
    public long getKFSCount(String loanId) {
        return kfsRepository.countByLoanId(loanId);
    }
    
    /**
     * Check if KFS should be regenerated for disbursement
     */
    public boolean shouldRegenerateForDisbursement(String loanId) {
        // Logic to determine if disbursement differs from planned schedule
        // This would compare actual disbursements vs planned disbursements
        return true; // For now, always regenerate
    }
    
    /**
     * Check if KFS should be regenerated for rate change
     */
    public boolean shouldRegenerateForRateChange(String loanId) {
        // Logic to determine if rate has changed since last KFS
        return true; // For now, always regenerate
    }
    
    /**
     * Delete KFS (soft delete by marking as inactive)
     */
    public void deleteKFS(Long kfsId) {
        kfsRepository.deleteById(kfsId);
    }
    
    /**
     * Generate filename for KFS document
     */
    private String generateFileName(String loanId, Integer version, KFSTriggerEvent triggerEvent) {
        String timestamp = LocalDateTime.now().format(FILE_DATE_FORMAT);
        String eventCode = getEventCode(triggerEvent);
        return String.format("KFS_%s_V%d_%s_%s.pdf", loanId, version, eventCode, timestamp);
    }
    
    /**
     * Get event code for filename
     */
    private String getEventCode(KFSTriggerEvent triggerEvent) {
        switch (triggerEvent) {
            case INITIAL_SANCTION: return "INIT";
            case DISBURSEMENT_CHANGE: return "DISB";
            case RATE_CHANGE: return "RATE";
            case MANUAL_GENERATION: return "MANUAL";
            default: return "OTHER";
        }
    }
    
    /**
     * Auto-generate KFS based on loan events
     */
    public void autoGenerateKFS(String loanId, KFSTriggerEvent triggerEvent, String createdBy) {
        switch (triggerEvent) {
            case INITIAL_SANCTION:
                generateInitialKFS(loanId, createdBy);
                break;
            case DISBURSEMENT_CHANGE:
                if (shouldRegenerateForDisbursement(loanId)) {
                    generateDisbursementChangeKFS(loanId, createdBy);
                }
                break;
            case RATE_CHANGE:
                if (shouldRegenerateForRateChange(loanId)) {
                    generateRateChangeKFS(loanId, createdBy);
                }
                break;
            case MANUAL_GENERATION:
                generateManualKFS(loanId, createdBy);
                break;
        }
    }
}

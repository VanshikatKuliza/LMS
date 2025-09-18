package com.lms.controller;

import com.lms.entity.KFSEntity;
import com.lms.entity.KFSTriggerEvent;
import com.lms.service.KFSService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v2/kfs")
@CrossOrigin(origins = "*")
public class KFSController {
    
    @Autowired
    private KFSService kfsService;
    
    /**
     * Generate KFS manually
     */
    @PostMapping("/loan/{loanId}/generate")
    public ResponseEntity<Map<String, Object>> generateKFS(
            @PathVariable String loanId,
            @RequestParam(defaultValue = "SYSTEM") String createdBy) {
        
        try {
            KFSEntity kfs = kfsService.generateManualKFS(loanId, createdBy);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "KFS generated successfully");
            response.put("kfsId", kfs.getId());
            response.put("version", kfs.getVersionNumber());
            response.put("fileName", kfs.getFileName());
            response.put("generatedDate", kfs.getGeneratedDate());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to generate KFS: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Get latest KFS for a loan
     */
    @GetMapping("/loan/{loanId}/latest")
    public ResponseEntity<Map<String, Object>> getLatestKFS(@PathVariable String loanId) {
        Optional<KFSEntity> kfsOpt = kfsService.getLatestKFS(loanId);
        
        if (kfsOpt.isPresent()) {
            KFSEntity kfs = kfsOpt.get();
            Map<String, Object> response = createKFSResponse(kfs);
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "No KFS found for loan: " + loanId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Get all KFS versions for a loan
     */
    @GetMapping("/loan/{loanId}/versions")
    public ResponseEntity<Map<String, Object>> getAllKFSVersions(@PathVariable String loanId) {
        List<KFSEntity> kfsList = kfsService.getAllKFSVersions(loanId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("loanId", loanId);
        response.put("totalVersions", kfsList.size());
        response.put("versions", kfsList.stream().map(this::createKFSResponse).toArray());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get specific KFS version
     */
    @GetMapping("/loan/{loanId}/version/{versionNumber}")
    public ResponseEntity<Map<String, Object>> getKFSByVersion(
            @PathVariable String loanId, 
            @PathVariable Integer versionNumber) {
        
        Optional<KFSEntity> kfsOpt = kfsService.getKFSByVersion(loanId, versionNumber);
        
        if (kfsOpt.isPresent()) {
            KFSEntity kfs = kfsOpt.get();
            Map<String, Object> response = createKFSResponse(kfs);
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "KFS version " + versionNumber + " not found for loan: " + loanId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Download KFS PDF
     */
    @GetMapping("/download/{kfsId}")
    public ResponseEntity<byte[]> downloadKFS(@PathVariable Long kfsId) {
        try {
            Optional<KFSEntity> kfsOpt = kfsService.getKFSById(kfsId);
            
            if (kfsOpt.isPresent()) {
                KFSEntity kfs = kfsOpt.get();
                
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_PDF);
                headers.setContentDispositionFormData("attachment", kfs.getFileName());
                headers.setContentLength(kfs.getPdfContent().length);
                
                return new ResponseEntity<>(kfs.getPdfContent(), headers, HttpStatus.OK);
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Download latest KFS PDF for a loan
     */
    @GetMapping("/loan/{loanId}/download/latest")
    public ResponseEntity<byte[]> downloadLatestKFS(@PathVariable String loanId) {
        try {
            Optional<KFSEntity> kfsOpt = kfsService.getLatestKFS(loanId);
            
            if (kfsOpt.isPresent()) {
                KFSEntity kfs = kfsOpt.get();
                
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_PDF);
                headers.setContentDispositionFormData("attachment", kfs.getFileName());
                headers.setContentLength(kfs.getPdfContent().length);
                
                return new ResponseEntity<>(kfs.getPdfContent(), headers, HttpStatus.OK);
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get KFS PDF content for preview (base64 encoded)
     */
    @GetMapping("/loan/{loanId}/preview/latest")
    public ResponseEntity<Map<String, Object>> previewLatestKFS(@PathVariable String loanId) {
        try {
            Optional<KFSEntity> kfsOpt = kfsService.getLatestKFS(loanId);
            
            if (kfsOpt.isPresent()) {
                KFSEntity kfs = kfsOpt.get();
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("kfsId", kfs.getId());
                response.put("version", kfs.getVersionNumber());
                response.put("fileName", kfs.getFileName());
                response.put("pdfContent", java.util.Base64.getEncoder().encodeToString(kfs.getPdfContent()));
                response.put("generatedDate", kfs.getGeneratedDate());
                response.put("triggerEvent", kfs.getTriggerEvent());
                
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "No KFS found for loan: " + loanId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to get KFS preview: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Auto-generate KFS based on trigger event
     */
    @PostMapping("/loan/{loanId}/auto-generate")
    public ResponseEntity<Map<String, Object>> autoGenerateKFS(
            @PathVariable String loanId,
            @RequestParam KFSTriggerEvent triggerEvent,
            @RequestParam(defaultValue = "SYSTEM") String createdBy) {
        
        try {
            kfsService.autoGenerateKFS(loanId, triggerEvent, createdBy);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "KFS auto-generated successfully for trigger: " + triggerEvent);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to auto-generate KFS: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Get KFS statistics for a loan
     */
    @GetMapping("/loan/{loanId}/stats")
    public ResponseEntity<Map<String, Object>> getKFSStats(@PathVariable String loanId) {
        Map<String, Object> response = new HashMap<>();
        response.put("loanId", loanId);
        response.put("totalVersions", kfsService.getKFSCount(loanId));
        
        Optional<KFSEntity> latestKFS = kfsService.getLatestKFS(loanId);
        if (latestKFS.isPresent()) {
            response.put("latestVersion", latestKFS.get().getVersionNumber());
            response.put("lastGenerated", latestKFS.get().getGeneratedDate());
            response.put("lastTrigger", latestKFS.get().getTriggerEvent());
        }
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Helper method to create KFS response object
     */
    private Map<String, Object> createKFSResponse(KFSEntity kfs) {
        Map<String, Object> response = new HashMap<>();
        response.put("kfsId", kfs.getId());
        response.put("loanId", kfs.getLoanId());
        response.put("version", kfs.getVersionNumber());
        response.put("triggerEvent", kfs.getTriggerEvent());
        response.put("generatedDate", kfs.getGeneratedDate());
        response.put("fileName", kfs.getFileName());
        response.put("fileSize", kfs.getFileSize());
        response.put("createdBy", kfs.getCreatedBy());
        response.put("description", kfs.getDescription());
        return response;
    }
}

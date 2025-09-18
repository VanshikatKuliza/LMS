package com.lms.dto;

import com.lms.entity.RatePhaseEntityV2;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class RatePhaseResponseDTO {
    private Long ratePhaseId;
    private String loanId;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private BigDecimal finalRate;
    private String benchmark;
    private BigDecimal benchmarkRate;
    private BigDecimal spread;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    // Constructor
    public RatePhaseResponseDTO() {}

    public RatePhaseResponseDTO(RatePhaseEntityV2 ratePhase) {
        this.ratePhaseId = ratePhase.getRatePhaseId();
        this.loanId = ratePhase.getLoan() != null ? ratePhase.getLoan().getLoanId() : null;
        this.effectiveFrom = ratePhase.getEffectiveFrom();
        this.effectiveTo = ratePhase.getEffectiveTo();
        this.finalRate = ratePhase.getFinalRate();
        this.benchmark = ratePhase.getBenchmark() != null ? ratePhase.getBenchmark().toString() : null;
        this.benchmarkRate = ratePhase.getBenchmarkRate();
        this.spread = ratePhase.getSpread();
        this.reason = null; // Field doesn't exist in entity
        this.createdAt = ratePhase.getCreatedAt();
        this.updatedAt = ratePhase.getUpdatedAt();
        this.createdBy = ratePhase.getCreatedBy();
        this.updatedBy = ratePhase.getUpdatedBy();
    }

    // Getters and Setters
    public Long getRatePhaseId() { return ratePhaseId; }
    public void setRatePhaseId(Long ratePhaseId) { this.ratePhaseId = ratePhaseId; }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }

    public LocalDate getEffectiveTo() { return effectiveTo; }
    public void setEffectiveTo(LocalDate effectiveTo) { this.effectiveTo = effectiveTo; }

    public BigDecimal getFinalRate() { return finalRate; }
    public void setFinalRate(BigDecimal finalRate) { this.finalRate = finalRate; }

    public String getBenchmark() { return benchmark; }
    public void setBenchmark(String benchmark) { this.benchmark = benchmark; }

    public BigDecimal getBenchmarkRate() { return benchmarkRate; }
    public void setBenchmarkRate(BigDecimal benchmarkRate) { this.benchmarkRate = benchmarkRate; }

    public BigDecimal getSpread() { return spread; }
    public void setSpread(BigDecimal spread) { this.spread = spread; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
}

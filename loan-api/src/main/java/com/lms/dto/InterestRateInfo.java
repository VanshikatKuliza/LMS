package com.lms.dto;

import java.util.List;

public class InterestRateInfo {
    private double baseRate;
    private double spread;
    private double effectiveRate;
    private String rateType;
    private List<RatePhaseInfo> ratePhases;

    public InterestRateInfo() {}

    public InterestRateInfo(double baseRate, double spread, double effectiveRate, 
                           String rateType, List<RatePhaseInfo> ratePhases) {
        this.baseRate = baseRate;
        this.spread = spread;
        this.effectiveRate = effectiveRate;
        this.rateType = rateType;
        this.ratePhases = ratePhases;
    }

    public double getBaseRate() { return baseRate; }
    public void setBaseRate(double baseRate) { this.baseRate = baseRate; }

    public double getSpread() { return spread; }
    public void setSpread(double spread) { this.spread = spread; }

    public double getEffectiveRate() { return effectiveRate; }
    public void setEffectiveRate(double effectiveRate) { this.effectiveRate = effectiveRate; }

    public String getRateType() { return rateType; }
    public void setRateType(String rateType) { this.rateType = rateType; }

    public List<RatePhaseInfo> getRatePhases() { return ratePhases; }
    public void setRatePhases(List<RatePhaseInfo> ratePhases) { this.ratePhases = ratePhases; }

    public static class RatePhaseInfo {
        private String startDate;
        private String endDate;
        private double rate;
        private int durationMonths;

        public RatePhaseInfo() {}

        public RatePhaseInfo(String startDate, String endDate, double rate, int durationMonths) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.rate = rate;
            this.durationMonths = durationMonths;
        }

        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }

        public String getEndDate() { return endDate; }
        public void setEndDate(String endDate) { this.endDate = endDate; }

        public double getRate() { return rate; }
        public void setRate(double rate) { this.rate = rate; }

        public int getDurationMonths() { return durationMonths; }
        public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }
    }
}

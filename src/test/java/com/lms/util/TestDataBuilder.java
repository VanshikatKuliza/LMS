package com.lms.util;

import com.lms.model.*;

/**
 * Utility class for building test data objects
 */
public class TestDataBuilder {
    
    public static class LoanBuilder {
        private double principal = 100000.0;
        private int totalMonths = 12;
        private int startYear = 2024;
        private int startMonth = 1;
        private CompoundingFrequency frequency = CompoundingFrequency.DAILY;
        private double tolerance = 0.01; // Default tolerance for floating point comparisons
        
        public LoanBuilder withPrincipal(double principal) {
            this.principal = principal;
            return this;
        }
        
        public LoanBuilder withTotalMonths(int totalMonths) {
            this.totalMonths = totalMonths;
            return this;
        }
        
        public LoanBuilder withStartDate(int year, int month) {
            this.startYear = year;
            this.startMonth = month;
            return this;
        }
        
        public LoanBuilder withCompoundingFrequency(CompoundingFrequency frequency) {
            this.frequency = frequency;
            return this;
        }
        
        public LoanBuilder withTolerance(double tolerance) {
            this.tolerance = tolerance;
            return this;
        }
        
        public EMILoan buildEMILoan(int option) {
            EMILoan loan = new EMILoan(principal, totalMonths, startYear, startMonth, frequency);
            loan.setOption(option);
            return loan;
        }
        
        public BulletLoan buildBulletLoan() {
            return new BulletLoan(principal, totalMonths, startYear, startMonth, frequency);
        }
        
        public BalloonLoan buildBalloonLoan(double balloonPct) {
            return new BalloonLoan(principal, totalMonths, startYear, startMonth, balloonPct, frequency);
        }
    }
    
    public static class RatePhaseBuilder {
        private int months = 12;
        private double annualRate = 10.0;
        private int moratoriumMonths = 0;
        private int moratoriumType = 0;
        private double partialEMI = 0.0;
        
        public RatePhaseBuilder withMonths(int months) {
            this.months = months;
            return this;
        }
        
        public RatePhaseBuilder withAnnualRate(double annualRate) {
            this.annualRate = annualRate;
            return this;
        }
        
        public RatePhaseBuilder withMoratorium(int months, int type, double partialEMI) {
            this.moratoriumMonths = months;
            this.moratoriumType = type;
            this.partialEMI = partialEMI;
            return this;
        }
        
        public RatePhase build() {
            return new RatePhase(months, annualRate, moratoriumMonths, moratoriumType, partialEMI);
        }
    }
    
    public static LoanBuilder loan() {
        return new LoanBuilder();
    }
    
    public static RatePhaseBuilder ratePhase() {
        return new RatePhaseBuilder();
    }
    
    // Common test scenarios
    public static RatePhase standardRate() {
        return ratePhase().withMonths(12).withAnnualRate(10.0).build();
    }
    
    public static RatePhase highRate() {
        return ratePhase().withMonths(12).withAnnualRate(15.0).build();
    }
    
    public static RatePhase lowRate() {
        return ratePhase().withMonths(12).withAnnualRate(5.0).build();
    }
}

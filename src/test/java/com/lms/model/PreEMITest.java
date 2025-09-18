package com.lms.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pre-EMI Loan Tests")
public class PreEMITest {
    
    private EMILoan loan;
    private static final double PRINCIPAL = 1000000.0; // 10 Lakhs
    private static final int TENURE = 24; // 2 years
    private static final double DELTA = 1.0; // Allowed delta for double comparisons
    
    @Nested
    @DisplayName("Basic Pre-EMI Functionality")
    class BasicPreEMI {
        
        @BeforeEach
        void setUp() {
            loan = new EMILoan(PRINCIPAL, TENURE, 2024, 1, CompoundingFrequency.MONTHLY);
            loan.setOption(1); // Fixed tenure
        }
        
        @Test
        @DisplayName("Should calculate pre-EMI interest on disbursed amount only")
        void shouldCalculatePreEMIOnDisbursedAmount() {
            // First phase: 6 months with 50% disbursement (5L)
            loan.addPhase(new RatePhase(6, 12.0, 0, 0, 0, true, PRINCIPAL * 0.5));
            
            // Second phase: 18 months with remaining 50% disbursement (5L)
            loan.addPhase(new RatePhase(18, 12.0, 0, 0, 0, true, PRINCIPAL * 0.5));
            
            loan.simulate();
            List<AmortizationEntry> schedule = loan.getAmortizationSchedule();
            
            // First 6 months: Interest only on 5L (50% of principal)
            double expectedMonthlyInterest = (PRINCIPAL * 0.5) * (12.0 / 12 / 100);
            
            for (int i = 0; i < 6; i++) {
                AmortizationEntry entry = schedule.get(i);
                assertEquals(0, entry.getPrincipalPayment(), DELTA,
                    "Pre-EMI period should have no principal payment");
                assertEquals(expectedMonthlyInterest, entry.getInterest(), DELTA,
                    "Pre-EMI interest should be on 50% of principal");
                assertEquals(PRINCIPAL * 0.5, entry.getOpeningBalance(), DELTA,
                    "Opening balance should be 50% of principal during pre-EMI");
            }
            
            // After 6 months: Full EMI starts with principal payments
            AmortizationEntry firstEMI = schedule.get(6);
            assertTrue(firstEMI.getPrincipalPayment() > 0,
                "Should have principal payment after pre-EMI period");
            
            // Verify final balance is zero
            AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            assertEquals(0, lastEntry.getClosingBalance(), DELTA,
                "Final balance should be zero for fixed tenure loan");
        }
        
        @Test
        @DisplayName("Should handle multiple disbursement phases")
        void shouldHandleMultipleDisbursementPhases() {
            // Phase 1: 3 months, 25% disbursed (2.5L)
            loan.addPhase(new RatePhase(3, 12.0, 0, 0, 0, true, PRINCIPAL * 0.25));
            
            // Phase 2: 3 months, additional 25% (total 50% = 5L)
            loan.addPhase(new RatePhase(3, 12.0, 0, 0, 0, true, PRINCIPAL * 0.25));
            
            // Phase 3: 18 months, remaining 50% (total 100% = 10L)
            loan.addPhase(new RatePhase(18, 12.0, 0, 0, 0, true, PRINCIPAL * 0.5));
            
            loan.simulate();
            List<AmortizationEntry> schedule = loan.getAmortizationSchedule();
            
            // First 3 months: Interest on 2.5L (25%)
            double expectedInterestPhase1 = (PRINCIPAL * 0.25) * (12.0 / 12 / 100);
            for (int i = 0; i < 3; i++) {
                AmortizationEntry entry = schedule.get(i);
                assertEquals(0, entry.getPrincipalPayment(), DELTA);
                assertEquals(expectedInterestPhase1, entry.getInterest(), DELTA,
                    "First phase interest should be on 25% of principal");
            }
            
            // Next 3 months: Interest on 5L (50%)
            double expectedInterestPhase2 = (PRINCIPAL * 0.5) * (12.0 / 12 / 100);
            for (int i = 3; i < 6; i++) {
                AmortizationEntry entry = schedule.get(i);
                assertEquals(0, entry.getPrincipalPayment(), DELTA);
                assertEquals(expectedInterestPhase2, entry.getInterest(), DELTA,
                    "Second phase interest should be on 50% of principal");
            }
            
            // After 6 months: Full EMI starts
            AmortizationEntry firstEMI = schedule.get(6);
            assertTrue(firstEMI.getPrincipalPayment() > 0,
                "Should have principal payment after full disbursement");
                
            // Verify final balance is zero
            AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            assertEquals(0, lastEntry.getClosingBalance(), DELTA);
        }
    }
    
    @Nested
    @DisplayName("Fixed EMI Option")
    class FixedEMIOption {
        
        @Test
        @DisplayName("Should handle fixed EMI with pre-EMI")
        void shouldHandleFixedEMIWithPreEMI() {
            EMILoan fixedEMILoan = new EMILoan(PRINCIPAL, TENURE, 2024, 1, CompoundingFrequency.MONTHLY);
            fixedEMILoan.setOption(2); // Fixed EMI
            
            // Phase 1: 6 months pre-EMI with 50% disbursement
            fixedEMILoan.addPhase(new RatePhase(6, 12.0, 0, 0, 0, true, PRINCIPAL * 0.5));
            
            // Phase 2: 18 months with remaining 50% and fixed EMI
            fixedEMILoan.addPhase(new RatePhase(18, 12.0, 0, 0, 0, true, PRINCIPAL * 0.5));
            
            fixedEMILoan.simulate();
            List<AmortizationEntry> schedule = fixedEMILoan.getAmortizationSchedule();
            
            // Verify pre-EMI period (first 6 months)
            double expectedPreEMIInterest = (PRINCIPAL * 0.5) * (12.0 / 12 / 100);
            for (int i = 0; i < 6; i++) {
                AmortizationEntry entry = schedule.get(i);
                assertEquals(0, entry.getPrincipalPayment(), DELTA,
                    "Pre-EMI period should have no principal payment");
                assertEquals(expectedPreEMIInterest, entry.getInterest(), DELTA,
                    "Pre-EMI interest should be on 50% of principal");
            }
            
            // Get the fixed EMI amount (should be based on full principal)
            double emiAmount = schedule.get(6).getEmiPayment();
            
            // Verify fixed EMI after pre-EMI (months 7-24)
            for (int i = 6; i < schedule.size(); i++) {
                assertEquals(emiAmount, schedule.get(i).getEmiPayment(), DELTA,
                    "EMI amount should remain fixed after pre-EMI period");
            }
            
            // Verify final balance is zero (or very close due to rounding)
            AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            assertEquals(0, lastEntry.getClosingBalance(), 1.0,
                "Final balance should be close to zero");
        }
    }
    
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {
        
        @Test
        @DisplayName("Should handle full disbursement from start (no pre-EMI)")
        void shouldHandleFullDisbursement() {
            EMILoan loan = new EMILoan(PRINCIPAL, 12, 2024, 1, CompoundingFrequency.MONTHLY);
            loan.setOption(1);
            
            // Single phase with full disbursement (no pre-EMI)
            loan.addPhase(new RatePhase(12, 12.0, 0, 0, 0, true, PRINCIPAL, true));
            
            loan.simulate();
            List<AmortizationEntry> schedule = loan.getAmortizationSchedule();
            
            // First month should have principal payment (no pre-EMI)
            assertTrue(schedule.get(0).getPrincipalPayment() > 0, 
                "Should have principal payment from first month with full disbursement");
            
            // Verify all months have principal payments
            for (AmortizationEntry entry : schedule) {
                assertTrue(entry.getPrincipalPayment() > 0, 
                    "All months should have principal payments with full disbursement");
            }
        }
        
        @Test
        @DisplayName("Should handle zero disbursement phase")
        void shouldHandleZeroDisbursement() {
            EMILoan loan = new EMILoan(PRINCIPAL, 12, 2024, 1, CompoundingFrequency.MONTHLY);
            loan.setOption(1);
            
            // Phase 1: 3 months with no disbursement
            loan.addPhase(new RatePhase(3, 12.0, 0, 0, 0, false, 0));
            
            // Phase 2: 9 months with full disbursement
            loan.addPhase(new RatePhase(9, 12.0, 0, 0, 0, true, PRINCIPAL, true));
            
            loan.simulate();
            List<AmortizationEntry> schedule = loan.getAmortizationSchedule();
            
            // First 3 months: No payments (no disbursement)
            for (int i = 0; i < 3; i++) {
                assertEquals(0, schedule.get(i).getPrincipalPayment(), DELTA);
                assertEquals(0, schedule.get(i).getInterest(), DELTA);
                assertEquals(0, schedule.get(i).getOpeningBalance(), DELTA);
            }
            
            // After disbursement: Should have normal EMI payments
            assertTrue(schedule.get(3).getPrincipalPayment() > 0, 
                "Should have principal payment after disbursement");
            
            // Verify final balance is zero
            AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            assertEquals(0, lastEntry.getClosingBalance(), DELTA);
        }
        
        @Test
        @DisplayName("Should track pre-EMI and regular interest separately")
        void shouldTrackInterestSeparately() {
            EMILoan loan = new EMILoan(PRINCIPAL, 24, 2024, 1, CompoundingFrequency.MONTHLY);
            loan.setOption(1);
            
            // Phase 1: 6 months with 50% disbursement (pre-EMI)
            loan.addPhase(new RatePhase(6, 12.0, 0, 0, 0, true, PRINCIPAL * 0.5));
            
            // Phase 2: 18 months with remaining 50% (regular EMI)
            loan.addPhase(new RatePhase(18, 12.0, 0, 0, 0, true, PRINCIPAL * 0.5, true));
            
            loan.simulate();
            LoanSummary summary = loan.getLoanSummary();
            
            // Verify pre-EMI interest is tracked
            assertTrue(summary.getPreEmiInterestPaid() > 0,
                "Should track pre-EMI interest");
                
            // Verify regular EMI interest is tracked
            assertTrue(summary.getRegularEmiInterestPaid() > 0,
                "Should track regular EMI interest");
                
            // Verify total interest is sum of both
            assertEquals(
                summary.getPreEmiInterestPaid() + summary.getRegularEmiInterestPaid(),
                summary.getTotalInterestPaid(),
                DELTA,
                "Total interest should be sum of pre-EMI and regular EMI interest"
            );
        }
        
        @Test
        @DisplayName("Should handle zero interest rate")
        void shouldHandleZeroInterestRate() {
            EMILoan zeroInterestLoan = new EMILoan(PRINCIPAL, 12, 2024, 1, CompoundingFrequency.MONTHLY);
            zeroInterestLoan.addPhase(new RatePhase(12, 0.0, 0, 0, 0));
            
            zeroInterestLoan.simulate();
            List<AmortizationEntry> schedule = zeroInterestLoan.getAmortizationSchedule();
            
            // With 0% interest, EMI should equal principal / months
            double expectedEMI = PRINCIPAL / 12;
            assertEquals(expectedEMI, schedule.get(0).getEmiPayment(), 1.0,
                "EMI should equal principal/tenure with 0% interest");
        }
    }
}

package com.lms.model;

import com.lms.util.TestDataBuilder;
import com.lms.util.LoanTestAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Bullet Loan Tests")
class BulletLoanTest {

    private BulletLoan bulletLoan;

    @BeforeEach
    void setUp() {
        bulletLoan = TestDataBuilder.loan()
            .withPrincipal(100000.0)
            .withTotalMonths(12)
            .withStartDate(2024, 1)
            .buildBulletLoan();
    }

    @Nested
    @DisplayName("Basic Loan Properties")
    class BasicProperties {

        @Test
        @DisplayName("Should create bullet loan with correct properties")
        void shouldCreateBulletLoanWithCorrectProperties() {
            assertEquals(100000.0, bulletLoan.getPrincipal());
            assertEquals(12, bulletLoan.getTotalMonths());
            assertEquals(2024, bulletLoan.getStartYear());
            assertEquals(1, bulletLoan.getStartMonth());
        }

        @Test
        @DisplayName("Should initialize with empty amortization schedule")
        void shouldInitializeWithEmptyAmortizationSchedule() {
            assertTrue(bulletLoan.getAmortizationSchedule().isEmpty());
        }
    }

    @Nested
    @DisplayName("Bullet Loan Simulation")
    class BulletLoanSimulation {

        @Test
        @DisplayName("Should simulate bullet loan correctly")
        void shouldSimulateBulletLoanCorrectly() {
            bulletLoan.addPhase(TestDataBuilder.standardRate());
            
            bulletLoan.simulate();
            
            List<AmortizationEntry> schedule = bulletLoan.getAmortizationSchedule();
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
            assertEquals(12, schedule.size());
            
            // Verify no EMI payments (all should be 0)
            for (AmortizationEntry entry : schedule) {
                assertEquals(0.0, entry.getEmiPayment(), 
                    "Bullet loan should have no EMI payments");
                assertEquals(0.0, entry.getPrincipalPayment(), 
                    "Bullet loan should have no principal payments during tenure");
            }
            
            // Verify balance increases over time (compound interest)
            LoanTestAssertions.assertIncreasingBalance(schedule);
        }

        @Test
        @DisplayName("Should calculate correct final bullet payment")
        void shouldCalculateCorrectFinalBulletPayment() {
            bulletLoan.addPhase(TestDataBuilder.standardRate());
            
            bulletLoan.simulate();
            
            double finalPayment = bulletLoan.getFinalBulletPayment();
            
            // Final payment should be greater than principal due to compound interest
            assertTrue(finalPayment > bulletLoan.getPrincipal(),
                "Final bullet payment should be greater than principal");
            
            // Should match the closing balance of last entry
            List<AmortizationEntry> schedule = bulletLoan.getAmortizationSchedule();
            AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            LoanTestAssertions.assertAmountEquals(finalPayment, lastEntry.getClosingBalance());
        }

        @Test
        @DisplayName("Should handle multiple rate phases")
        void shouldHandleMultipleRatePhases() {
            // Add two different rate phases
            bulletLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(6)
                .withAnnualRate(8.0)
                .build());
            bulletLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(6)
                .withAnnualRate(12.0)
                .build());
            
            bulletLoan.simulate();
            
            List<AmortizationEntry> schedule = bulletLoan.getAmortizationSchedule();
            assertEquals(12, schedule.size());
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
            
            // Interest rates should be different in different phases
            double firstPhaseInterest = schedule.get(0).getInterest();
            double secondPhaseInterest = schedule.get(6).getInterest();
            assertNotEquals(firstPhaseInterest, secondPhaseInterest, 0.01,
                "Interest amounts should differ between rate phases");
        }
    }

    @Nested
    @DisplayName("Interest Calculations")
    class InterestCalculations {

        @Test
        @DisplayName("Should calculate compound interest correctly")
        void shouldCalculateCompoundInterestCorrectly() {
            bulletLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(12)
                .withAnnualRate(12.0) // 12% annual rate for easier calculation
                .build());
            
            bulletLoan.simulate();
            
            List<AmortizationEntry> schedule = bulletLoan.getAmortizationSchedule();
            
            // Each month's opening balance should be previous month's closing balance
            for (int i = 1; i < schedule.size(); i++) {
                LoanTestAssertions.assertAmountEquals(
                    schedule.get(i-1).getClosingBalance(),
                    schedule.get(i).getOpeningBalance(),
                    "Opening balance should equal previous closing balance"
                );
            }
        }

        @Test
        @DisplayName("Should handle zero interest rate")
        void shouldHandleZeroInterestRate() {
            bulletLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(12)
                .withAnnualRate(0.0)
                .build());
            
            bulletLoan.simulate();
            
            List<AmortizationEntry> schedule = bulletLoan.getAmortizationSchedule();
            
            // With zero interest, all balances should remain the same
            for (AmortizationEntry entry : schedule) {
                assertEquals(0.0, entry.getInterest(), 
                    "Interest should be zero with 0% rate");
                LoanTestAssertions.assertAmountEquals(bulletLoan.getPrincipal(), 
                    entry.getClosingBalance(),
                    "Balance should remain unchanged with 0% interest");
            }
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle single month loan")
        void shouldHandleSingleMonthLoan() {
            BulletLoan shortLoan = TestDataBuilder.loan()
                .withPrincipal(50000.0)
                .withTotalMonths(1)
                .buildBulletLoan();
            
            shortLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(1)
                .withAnnualRate(10.0)
                .build());
            
            shortLoan.simulate();
            
            List<AmortizationEntry> schedule = shortLoan.getAmortizationSchedule();
            assertEquals(1, schedule.size());
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
        }

        @Test
        @DisplayName("Should handle very high interest rate")
        void shouldHandleVeryHighInterestRate() {
            bulletLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(12)
                .withAnnualRate(50.0) // Very high rate
                .build());
            
            bulletLoan.simulate();
            
            List<AmortizationEntry> schedule = bulletLoan.getAmortizationSchedule();
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
            
            // Final payment should be significantly higher than principal
            double finalPayment = bulletLoan.getFinalBulletPayment();
            assertTrue(finalPayment > bulletLoan.getPrincipal() * 1.5,
                "High interest rate should result in much higher final payment");
        }

        @Test
        @DisplayName("Should handle negative interest rate gracefully")
        void shouldHandleNegativeInterestRateGracefully() {
            bulletLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(12)
                .withAnnualRate(-2.0) // Negative rate (deflation scenario)
                .build());
            
            bulletLoan.simulate();
            
            List<AmortizationEntry> schedule = bulletLoan.getAmortizationSchedule();
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
            
            // Final payment should be less than principal with negative rates
            double finalPayment = bulletLoan.getFinalBulletPayment();
            assertTrue(finalPayment < bulletLoan.getPrincipal(),
                "Negative interest rate should result in lower final payment");
        }
    }
}

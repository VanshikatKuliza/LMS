package com.lms.model;

import com.lms.util.TestDataBuilder;
import com.lms.util.LoanTestAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Balloon Loan Tests")
class BalloonLoanTest {

    private BalloonLoan balloonLoan;

    @BeforeEach
    void setUp() {
        balloonLoan = TestDataBuilder.loan()
            .withPrincipal(100000.0)
            .withTotalMonths(12)
            .withStartDate(2024, 1)
            .buildBalloonLoan(0.3); // 30% balloon
    }

    @Nested
    @DisplayName("Basic Loan Properties")
    class BasicProperties {

        @Test
        @DisplayName("Should create balloon loan with correct properties")
        void shouldCreateBalloonLoanWithCorrectProperties() {
            assertEquals(100000.0, balloonLoan.getPrincipal());
            assertEquals(12, balloonLoan.getTotalMonths());
            assertEquals(2024, balloonLoan.getStartYear());
            assertEquals(1, balloonLoan.getStartMonth());
            assertEquals(0.3, balloonLoan.getBalloonPct());
        }

        @Test
        @DisplayName("Should calculate balloon amount correctly")
        void shouldCalculateBalloonAmountCorrectly() {
            double expectedBalloonAmount = 100000.0 * 0.3;
            LoanTestAssertions.assertAmountEquals(expectedBalloonAmount, balloonLoan.getBalloonAmount());
        }

        @Test
        @DisplayName("Should initialize with empty amortization schedule")
        void shouldInitializeWithEmptyAmortizationSchedule() {
            assertTrue(balloonLoan.getAmortizationSchedule().isEmpty());
        }
    }

    @Nested
    @DisplayName("Balloon Loan Simulation")
    class BalloonLoanSimulation {

        @Test
        @DisplayName("Should simulate balloon loan correctly")
        void shouldSimulateBalloonLoanCorrectly() {
            balloonLoan.addPhase(TestDataBuilder.standardRate());
            
            balloonLoan.simulate();
            
            List<AmortizationEntry> schedule = balloonLoan.getAmortizationSchedule();
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
            assertEquals(12, schedule.size());
            
            // All EMI payments should be the same and positive
            double firstEMI = schedule.get(0).getEmiPayment();
            assertTrue(firstEMI > 0, "EMI payments should be positive");
            
            for (AmortizationEntry entry : schedule) {
                LoanTestAssertions.assertAmountEquals(firstEMI, entry.getEmiPayment(),
                    "All EMI payments should be equal in balloon loan");
            }
            
            // Balance should decrease over time
            LoanTestAssertions.assertDecreasingBalance(schedule);
        }

        @Test
        @DisplayName("Should calculate correct final balloon payment")
        void shouldCalculateCorrectFinalBalloonPayment() {
            balloonLoan.addPhase(TestDataBuilder.standardRate());
            
            balloonLoan.simulate();
            
            double finalPayment = balloonLoan.getFinalBalloonPayment();
            double balloonAmount = balloonLoan.getBalloonAmount();
            
            // Final payment should include balloon amount
            assertTrue(finalPayment >= balloonAmount,
                "Final payment should include balloon amount");
            
            // Should be sum of remaining balance and balloon amount
            List<AmortizationEntry> schedule = balloonLoan.getAmortizationSchedule();
            AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            double expectedFinal = lastEntry.getClosingBalance() + balloonAmount;
            LoanTestAssertions.assertAmountEquals(expectedFinal, finalPayment);
        }

        @Test
        @DisplayName("Should handle different balloon percentages")
        void shouldHandleDifferentBalloonPercentages() {
            // Test with 50% balloon
            BalloonLoan highBalloonLoan = TestDataBuilder.loan()
                .withPrincipal(100000.0)
                .withTotalMonths(12)
                .buildBalloonLoan(0.5);
            
            highBalloonLoan.addPhase(TestDataBuilder.standardRate());
            highBalloonLoan.simulate();
            
            // Test with 10% balloon
            BalloonLoan lowBalloonLoan = TestDataBuilder.loan()
                .withPrincipal(100000.0)
                .withTotalMonths(12)
                .buildBalloonLoan(0.1);
            
            lowBalloonLoan.addPhase(TestDataBuilder.standardRate());
            lowBalloonLoan.simulate();
            
            // Higher balloon percentage should result in lower EMI
            double highBalloonEMI = highBalloonLoan.getAmortizationSchedule().get(0).getEmiPayment();
            double lowBalloonEMI = lowBalloonLoan.getAmortizationSchedule().get(0).getEmiPayment();
            
            assertTrue(highBalloonEMI < lowBalloonEMI,
                "Higher balloon percentage should result in lower EMI");
        }
    }

    @Nested
    @DisplayName("EMI Calculations")
    class EMICalculations {

        @Test
        @DisplayName("Should calculate EMI only on amortized portion")
        void shouldCalculateEMIOnlyOnAmortizedPortion() {
            balloonLoan.addPhase(TestDataBuilder.standardRate());
            balloonLoan.simulate();
            
            List<AmortizationEntry> schedule = balloonLoan.getAmortizationSchedule();
            double emi = schedule.get(0).getEmiPayment();
            
            // EMI should be calculated on 70% of principal (100% - 30% balloon)
            // So it should be lower than EMI for full principal
            EMILoan fullEMILoan = TestDataBuilder.loan()
                .withPrincipal(100000.0)
                .withTotalMonths(12)
                .buildEMILoan(1);
            fullEMILoan.addPhase(TestDataBuilder.standardRate());
            fullEMILoan.simulate();
            
            double fullEMI = fullEMILoan.getAmortizationSchedule().get(0).getEmiPayment();
            
            assertTrue(emi < fullEMI,
                "Balloon loan EMI should be lower than full EMI loan");
        }

        @Test
        @DisplayName("Should handle multiple rate phases")
        void shouldHandleMultipleRatePhases() {
            balloonLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(6)
                .withAnnualRate(8.0)
                .build());
            balloonLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(6)
                .withAnnualRate(12.0)
                .build());
            
            balloonLoan.simulate();
            
            List<AmortizationEntry> schedule = balloonLoan.getAmortizationSchedule();
            assertEquals(12, schedule.size());
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle zero balloon percentage")
        void shouldHandleZeroBalloonPercentage() {
            BalloonLoan noBalloonLoan = TestDataBuilder.loan()
                .withPrincipal(100000.0)
                .withTotalMonths(12)
                .buildBalloonLoan(0.0); // No balloon
            
            noBalloonLoan.addPhase(TestDataBuilder.standardRate());
            noBalloonLoan.simulate();
            
            assertEquals(0.0, noBalloonLoan.getBalloonAmount());
            
            List<AmortizationEntry> schedule = noBalloonLoan.getAmortizationSchedule();
            AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            
            // Should behave like regular EMI loan - final balance near zero
            LoanTestAssertions.assertAmountEquals(0.0, lastEntry.getClosingBalance(), 
                "Zero balloon loan should have near-zero final balance");
        }

        @Test
        @DisplayName("Should handle 100% balloon percentage")
        void shouldHandle100PercentBalloonPercentage() {
            BalloonLoan fullBalloonLoan = TestDataBuilder.loan()
                .withPrincipal(100000.0)
                .withTotalMonths(12)
                .buildBalloonLoan(1.0); // 100% balloon
            
            fullBalloonLoan.addPhase(TestDataBuilder.standardRate());
            fullBalloonLoan.simulate();
            
            LoanTestAssertions.assertAmountEquals(100000.0, fullBalloonLoan.getBalloonAmount());
            
            List<AmortizationEntry> schedule = fullBalloonLoan.getAmortizationSchedule();
            
            // All EMI payments should be very small (close to zero)
            for (AmortizationEntry entry : schedule) {
                assertTrue(entry.getEmiPayment() < 100, // Very small EMI
                    "100% balloon loan should have very small EMI payments");
            }
        }

        @Test
        @DisplayName("Should handle short tenure loan")
        void shouldHandleShortTenureLoan() {
            BalloonLoan shortLoan = TestDataBuilder.loan()
                .withPrincipal(50000.0)
                .withTotalMonths(3)
                .buildBalloonLoan(0.4);
            
            shortLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(3)
                .withAnnualRate(15.0)
                .build());
            
            shortLoan.simulate();
            
            List<AmortizationEntry> schedule = shortLoan.getAmortizationSchedule();
            assertEquals(3, schedule.size());
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
        }
    }
}

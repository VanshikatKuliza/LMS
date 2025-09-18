package com.lms.integration;

import com.lms.model.*;
import com.lms.util.TestDataBuilder;
import com.lms.util.LoanTestAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Loan Integration Tests")
class LoanIntegrationTest {

    @Nested
    @DisplayName("Loan Comparison Tests")
    class LoanComparisonTests {

        @Test
        @DisplayName("Should compare total cost across different loan types")
        void shouldCompareTotalCostAcrossDifferentLoanTypes() {
            double principal = 100000.0;
            int months = 12;
            
            // Create all three loan types with same parameters
            EMILoan emiLoan = TestDataBuilder.loan()
                .withPrincipal(principal)
                .withTotalMonths(months)
                .buildEMILoan(1);
            
            BulletLoan bulletLoan = TestDataBuilder.loan()
                .withPrincipal(principal)
                .withTotalMonths(months)
                .buildBulletLoan();
            
            BalloonLoan balloonLoan = TestDataBuilder.loan()
                .withPrincipal(principal)
                .withTotalMonths(months)
                .buildBalloonLoan(0.3);
            
            // Add same rate phase to all
            RatePhase standardPhase = TestDataBuilder.standardRate();
            emiLoan.addPhase(standardPhase);
            bulletLoan.addPhase(standardPhase);
            balloonLoan.addPhase(standardPhase);
            
            // Simulate all loans
            emiLoan.simulate();
            bulletLoan.simulate();
            balloonLoan.simulate();
            
            // Calculate total costs
            double emiTotalCost = calculateTotalCost(emiLoan.getAmortizationSchedule());
            double bulletTotalCost = bulletLoan.getFinalBulletPayment();
            double balloonTotalCost = calculateTotalCost(balloonLoan.getAmortizationSchedule()) + 
                                   balloonLoan.getBalloonAmount();
            
            // Bullet loan should typically have highest total cost
            assertTrue(bulletTotalCost > emiTotalCost,
                "Bullet loan should cost more than EMI loan");
            assertTrue(bulletTotalCost > balloonTotalCost,
                "Bullet loan should cost more than balloon loan");
        }

        private double calculateTotalCost(List<AmortizationEntry> schedule) {
            return schedule.stream()
                .mapToDouble(entry -> entry.getEmiPayment())
                .sum();
        }
    }

    @Nested
    @DisplayName("Complex Scenario Tests")
    class ComplexScenarioTests {

        @Test
        @DisplayName("Should handle loan with multiple rate changes and moratorium")
        void shouldHandleLoanWithMultipleRateChangesAndMoratorium() {
            EMILoan complexLoan = TestDataBuilder.loan()
                .withPrincipal(500000.0)
                .withTotalMonths(24)
                .buildEMILoan(1);
            
            // Phase 1: 6 months at 8% with 2 months no EMI moratorium
            complexLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(6)
                .withAnnualRate(8.0)
                .withMoratorium(2, 1, 0.0)
                .build());
            
            // Phase 2: 12 months at 10%
            complexLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(12)
                .withAnnualRate(10.0)
                .build());
            
            // Phase 3: 6 months at 12%
            complexLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(6)
                .withAnnualRate(12.0)
                .build());
            
            complexLoan.simulate();
            
            List<AmortizationEntry> schedule = complexLoan.getAmortizationSchedule();
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
            
            // Should have 22 entries (24 - 2 moratorium months)
            assertEquals(22, schedule.size());
        }

        @Test
        @DisplayName("Should handle balloon loan with rate changes")
        void shouldHandleBalloonLoanWithRateChanges() {
            BalloonLoan complexBalloon = TestDataBuilder.loan()
                .withPrincipal(200000.0)
                .withTotalMonths(18)
                .buildBalloonLoan(0.4);
            
            // Phase 1: 9 months at 9%
            complexBalloon.addPhase(TestDataBuilder.ratePhase()
                .withMonths(9)
                .withAnnualRate(9.0)
                .build());
            
            // Phase 2: 9 months at 11%
            complexBalloon.addPhase(TestDataBuilder.ratePhase()
                .withMonths(9)
                .withAnnualRate(11.0)
                .build());
            
            complexBalloon.simulate();
            
            List<AmortizationEntry> schedule = complexBalloon.getAmortizationSchedule();
            assertEquals(18, schedule.size());
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
            
            // Verify balloon amount is correct
            double expectedBalloon = 200000.0 * 0.4;
            LoanTestAssertions.assertAmountEquals(expectedBalloon, complexBalloon.getBalloonAmount());
        }
    }

    @Nested
    @DisplayName("Performance Tests")
    class PerformanceTests {

        @Test
        @DisplayName("Should handle long tenure loan efficiently")
        void shouldHandleLongTenureLoanEfficiently() {
            EMILoan longLoan = TestDataBuilder.loan()
                .withPrincipal(1000000.0)
                .withTotalMonths(240) // 20 years
                .buildEMILoan(1);
            
            longLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(240)
                .withAnnualRate(8.5)
                .build());
            
            long startTime = System.currentTimeMillis();
            longLoan.simulate();
            long endTime = System.currentTimeMillis();
            
            // Should complete within reasonable time (less than 5 seconds)
            assertTrue(endTime - startTime < 5000,
                "Long tenure loan simulation should complete quickly");
            
            List<AmortizationEntry> schedule = longLoan.getAmortizationSchedule();
            assertEquals(240, schedule.size());
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
        }
    }
}

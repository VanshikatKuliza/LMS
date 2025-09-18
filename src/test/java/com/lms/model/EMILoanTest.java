package com.lms.model;

import com.lms.util.TestDataBuilder;
import com.lms.util.LoanTestAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EMI Loan Tests")
class EMILoanTest {

    private EMILoan fixedTenureLoan;
    private EMILoan fixedEMILoan;

    @BeforeEach
    void setUp() {
        fixedTenureLoan = TestDataBuilder.loan()
            .withPrincipal(100000.0)
            .withTotalMonths(12)
            .withStartDate(2024, 1)
            .buildEMILoan(1); // Fixed Tenure

        fixedEMILoan = TestDataBuilder.loan()
            .withPrincipal(100000.0)
            .withTotalMonths(12)
            .withStartDate(2024, 1)
            .buildEMILoan(2); // Fixed EMI
    }

    @Nested
    @DisplayName("Basic Loan Properties")
    class BasicProperties {

        @Test
        @DisplayName("Should create EMI loan with correct properties")
        void shouldCreateEMILoanWithCorrectProperties() {
            assertEquals(100000.0, fixedTenureLoan.getPrincipal());
            assertEquals(12, fixedTenureLoan.getTotalMonths());
            assertEquals(2024, fixedTenureLoan.getStartYear());
            assertEquals(1, fixedTenureLoan.getStartMonth());
            assertEquals(1, fixedTenureLoan.getOption());
        }

        @Test
        @DisplayName("Should initialize with empty amortization schedule")
        void shouldInitializeWithEmptyAmortizationSchedule() {
            assertTrue(fixedTenureLoan.getAmortizationSchedule().isEmpty());
        }
    }

    @Nested
    @DisplayName("Fixed Tenure Loan")
    class FixedTenureLoan {

        @Test
        @DisplayName("Should simulate fixed tenure loan correctly")
        void shouldSimulateFixedTenureLoanCorrectly() {
            // Add a single rate phase
            fixedTenureLoan.addPhase(TestDataBuilder.standardRate());
            
            // Simulate the loan
            fixedTenureLoan.simulate();
            
            // Verify amortization schedule
            List<AmortizationEntry> schedule = fixedTenureLoan.getAmortizationSchedule();
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
            assertEquals(12, schedule.size());
            
            // Verify balance decreases over time
            LoanTestAssertions.assertDecreasingBalance(schedule);
            
            // Final balance should be close to zero
            AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            LoanTestAssertions.assertAmountEquals(0.0, lastEntry.getClosingBalance(), 
                "Final balance should be zero for fixed tenure loan");
        }

        @Test
        @DisplayName("Should handle multiple rate phases")
        void shouldHandleMultipleRatePhases() {
            // Add two rate phases
            fixedTenureLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(6)
                .withAnnualRate(8.0)
                .build());
            fixedTenureLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(6)
                .withAnnualRate(12.0)
                .build());
            
            fixedTenureLoan.simulate();
            
            List<AmortizationEntry> schedule = fixedTenureLoan.getAmortizationSchedule();
            assertEquals(12, schedule.size());
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
        }
    }

    @Nested
    @DisplayName("Fixed EMI Loan")
    class FixedEMILoan {

        @Test
        @DisplayName("Should simulate fixed EMI loan correctly")
        void shouldSimulateFixedEMILoanCorrectly() {
            fixedEMILoan.addPhase(TestDataBuilder.standardRate());
            
            fixedEMILoan.simulate();
            
            List<AmortizationEntry> schedule = fixedEMILoan.getAmortizationSchedule();
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
            assertEquals(12, schedule.size());
            
            // All EMI payments should be the same
            double firstEMI = schedule.get(0).getEmiPayment();
            for (AmortizationEntry entry : schedule) {
                LoanTestAssertions.assertAmountEquals(firstEMI, entry.getEmiPayment(),
                    "All EMI payments should be equal in fixed EMI loan");
            }
        }
    }

    @Nested
    @DisplayName("Moratorium Tests")
    class MoratoriumTests {

        @Test
        @DisplayName("Should handle no EMI moratorium")
        void shouldHandleNoEMIMoratorium() {
            EMILoan loan = TestDataBuilder.loan()
                .withPrincipal(100000.0)
                .withTotalMonths(12)
                .buildEMILoan(1);
            
            // Add phase with 3 months no EMI moratorium
            loan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(12)
                .withAnnualRate(10.0)
                .withMoratorium(3, 1, 0.0) // No EMI moratorium
                .build());
            
            loan.simulate();
            
            List<AmortizationEntry> schedule = loan.getAmortizationSchedule();
            // Should have 9 EMI payments (12 - 3 moratorium months)
            assertEquals(9, schedule.size());
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
        }

        @Test
        @DisplayName("Should handle partial EMI moratorium")
        void shouldHandlePartialEMIMoratorium() {
            EMILoan loan = TestDataBuilder.loan()
                .withPrincipal(100000.0)
                .withTotalMonths(12)
                .buildEMILoan(1);
            
            // Add phase with 3 months partial EMI moratorium
            loan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(12)
                .withAnnualRate(10.0)
                .withMoratorium(3, 2, 5000.0) // Partial EMI moratorium
                .build());
            
            loan.simulate();
            
            List<AmortizationEntry> schedule = loan.getAmortizationSchedule();
            assertEquals(9, schedule.size());
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle very small principal amount")
        void shouldHandleVerySmallPrincipalAmount() {
            EMILoan smallLoan = TestDataBuilder.loan()
                .withPrincipal(1000.0)
                .withTotalMonths(6)
                .buildEMILoan(1);
            
            smallLoan.addPhase(TestDataBuilder.standardRate());
            smallLoan.simulate();
            
            List<AmortizationEntry> schedule = smallLoan.getAmortizationSchedule();
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
        }

        @Test
        @DisplayName("Should handle high interest rate")
        void shouldHandleHighInterestRate() {
            fixedTenureLoan.addPhase(TestDataBuilder.ratePhase()
                .withMonths(12)
                .withAnnualRate(25.0)
                .build());
            
            fixedTenureLoan.simulate();
            
            List<AmortizationEntry> schedule = fixedTenureLoan.getAmortizationSchedule();
            LoanTestAssertions.assertValidAmortizationSchedule(schedule);
        }
    }
}

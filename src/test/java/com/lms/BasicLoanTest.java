package com.lms;

import com.lms.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Basic Loan Functionality Tests")
class BasicLoanTest {

    @Test
    @DisplayName("Should create and simulate basic EMI loan")
    void shouldCreateAndSimulateBasicEMILoan() {
        // Create a simple EMI loan
        EMILoan loan = new EMILoan(100000.0, 12, 2024, 1, CompoundingFrequency.MONTHLY);
        loan.setOption(1); // Set option explicitly
        
        // Add a single rate phase
        loan.addPhase(new RatePhase(12, 10.0, 0, 0, 0.0));
        
        // Basic property checks
        assertEquals(100000.0, loan.getPrincipal(), 0.01);
        assertEquals(12, loan.getTotalMonths());
        assertEquals(1, loan.getOption());
        
        // Simulate without throwing exceptions
        assertDoesNotThrow(() -> loan.simulate());
        
        // Check that amortization schedule was created
        assertFalse(loan.getAmortizationSchedule().isEmpty());
    }

    @Test
    @DisplayName("Should create and simulate basic bullet loan")
    void shouldCreateAndSimulateBasicBulletLoan() {
        BulletLoan loan = new BulletLoan(50000.0, 6, 2024, 1);
        loan.addPhase(new RatePhase(6, 8.0, 0, 0, 0.0));
        
        assertEquals(50000.0, loan.getPrincipal(), 0.01);
        assertEquals(6, loan.getTotalMonths());
        
        assertDoesNotThrow(() -> loan.simulate());
        assertFalse(loan.getAmortizationSchedule().isEmpty());
        
        // Final payment should be greater than principal
        assertTrue(loan.getFinalBulletPayment() > loan.getPrincipal());
    }

    @Test
    @DisplayName("Should create and simulate basic balloon loan")
    void shouldCreateAndSimulateBasicBalloonLoan() {
        BalloonLoan loan = new BalloonLoan(80000.0, 12, 2024, 1, 0.25);
        loan.addPhase(new RatePhase(12, 9.0, 0, 0, 0.0));
        
        assertEquals(80000.0, loan.getPrincipal(), 0.01);
        assertEquals(0.25, loan.getBalloonPct(), 0.01);
        assertEquals(20000.0, loan.getBalloonAmount(), 0.01);
        
        assertDoesNotThrow(() -> loan.simulate());
        assertFalse(loan.getAmortizationSchedule().isEmpty());
    }

    @Test
    @DisplayName("Should handle rate phase properties correctly")
    void shouldHandleRatePhasePropertiesCorrectly() {
        RatePhase phase = new RatePhase(24, 12.5, 3, 2, 1500.0);
        
        assertEquals(24, phase.getMonths());
        assertEquals(12.5, phase.getAnnualRate(), 0.01);
        assertEquals(3, phase.getMoratoriumMonths());
        assertEquals(2, phase.getMoratoriumType());
        assertEquals(1500.0, phase.getPartialEMI(), 0.01);
    }

    @Test
    @DisplayName("Should create amortization entries correctly")
    void shouldCreateAmortizationEntriesCorrectly() {
        AmortizationEntry entry = new AmortizationEntry(
            "2024-01", 100000.0, 833.33, 8000.0, 8833.33, 92000.0
        );
        
        assertEquals("2024-01", entry.getMonth());
        assertEquals(100000.0, entry.getOpeningBalance(), 0.01);
        assertEquals(833.33, entry.getInterest(), 0.01);
        assertEquals(8000.0, entry.getPrincipalPayment(), 0.01);
        assertEquals(8833.33, entry.getEmiPayment(), 0.01);
        assertEquals(92000.0, entry.getClosingBalance(), 0.01);
    }
}

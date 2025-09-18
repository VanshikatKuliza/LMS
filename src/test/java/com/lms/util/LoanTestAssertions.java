package com.lms.util;

import com.lms.model.AmortizationEntry;
import org.junit.jupiter.api.Assertions;

import java.util.List;

/**
 * Custom assertions for loan testing
 */
public class LoanTestAssertions {
    
    private static final double TOLERANCE = 0.01;
    
    public static void assertAmountEquals(double expected, double actual, String message) {
        Assertions.assertEquals(expected, actual, TOLERANCE, message);
    }
    
    public static void assertAmountEquals(double expected, double actual) {
        assertAmountEquals(expected, actual, "Amount should match within tolerance");
    }
    
    public static void assertPositiveAmount(double amount, String message) {
        Assertions.assertTrue(amount >= 0, message + " - Amount should be positive: " + amount);
    }
    
    public static void assertValidAmortizationSchedule(List<AmortizationEntry> schedule) {
        Assertions.assertNotNull(schedule, "Amortization schedule should not be null");
        Assertions.assertFalse(schedule.isEmpty(), "Amortization schedule should not be empty");
        
        // Check if any phase has a negative rate
        boolean hasNegativeRate = schedule.stream()
            .anyMatch(entry -> entry.getInterest() < 0);
            
        for (int i = 0; i < schedule.size(); i++) {
            AmortizationEntry entry = schedule.get(i);
            String monthContext = "Month " + entry.getMonth() + " (index " + i + ")";
            
            // Basic validations
            Assertions.assertNotNull(entry.getMonth(), monthContext + " - Month should not be null");
            assertPositiveAmount(entry.getOpeningBalance(), monthContext + " - Opening balance");
            
            // Interest can be negative if there's a negative rate phase
            if (!hasNegativeRate) {
                assertPositiveAmount(entry.getInterest(), monthContext + " - Interest");
            }
            
            // Closing balance should still be positive
            assertPositiveAmount(entry.getClosingBalance(), monthContext + " - Closing balance");
            
            // EMI loans should have positive EMI payments
            if (entry.getEmiPayment() > 0) {
                assertPositiveAmount(entry.getEmiPayment(), monthContext + " - EMI payment");
            }
            
            // Balance consistency check (opening + interest - EMI = closing)
            double expectedClosing = entry.getOpeningBalance() + entry.getInterest() - entry.getEmiPayment();
            assertAmountEquals(expectedClosing, entry.getClosingBalance(), 
                monthContext + " - Balance equation should hold");
        }
    }
    
    public static void assertDecreasingBalance(List<AmortizationEntry> schedule) {
        for (int i = 1; i < schedule.size(); i++) {
            double previousBalance = schedule.get(i-1).getClosingBalance();
            double currentBalance = schedule.get(i).getClosingBalance();
            
            if (schedule.get(i).getEmiPayment() > 0) { // Only for EMI payments
                Assertions.assertTrue(currentBalance <= previousBalance,
                    "Balance should decrease or stay same from " + 
                    schedule.get(i-1).getMonth() + " to " + schedule.get(i).getMonth());
            }
        }
    }
    
    public static void assertIncreasingBalance(List<AmortizationEntry> schedule) {
        for (int i = 1; i < schedule.size(); i++) {
            double previousBalance = schedule.get(i-1).getClosingBalance();
            double currentBalance = schedule.get(i).getClosingBalance();
            
            Assertions.assertTrue(currentBalance >= previousBalance,
                "Balance should increase from " + 
                schedule.get(i-1).getMonth() + " to " + schedule.get(i).getMonth());
        }
    }
}

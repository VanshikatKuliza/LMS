package com.lms.simulator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

/**
 * Comprehensive test suite for the unified LoanSimulator implementation
 */
@DisplayName("Loan Simulator Tests")
class LoanSimulatorTest {

    private static final double DELTA = 1.0; // Tolerance for floating point comparisons
    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        // Capture console output for testing
        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
    }

    void tearDown() {
        System.setOut(originalOut);
    }

    @Nested
    @DisplayName("EMI Loan Tests")
    class EMILoanTests {

        @Test
        @DisplayName("Should create EMI loan with correct properties")
        void shouldCreateEMILoanWithCorrectProperties() {
            // Create EMI loan using reflection to access inner classes
            try {
                // Load the LoanSimulator class
                Class<?> loanSimulatorClass = Class.forName("LoanSimulator");
                
                // Get inner classes
                Class<?> emiLoanClass = null;
                Class<?> compoundingTypeClass = null;
                Class<?> ratePhaseClass = null;
                
                for (Class<?> innerClass : loanSimulatorClass.getDeclaredClasses()) {
                    if (innerClass.getSimpleName().equals("EMILoan")) {
                        emiLoanClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("CompoundingType")) {
                        compoundingTypeClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("RatePhase")) {
                        ratePhaseClass = innerClass;
                    }
                }
                
                assertNotNull(emiLoanClass, "EMILoan class should exist");
                assertNotNull(compoundingTypeClass, "CompoundingType enum should exist");
                assertNotNull(ratePhaseClass, "RatePhase class should exist");
                
                // Get DAILY enum constant
                Object dailyCompounding = compoundingTypeClass.getField("DAILY").get(null);
                
                // Create EMI loan instance
                Object emiLoan = emiLoanClass.getConstructor(double.class, int.class, int.class, int.class, int.class, compoundingTypeClass)
                    .newInstance(100000.0, 12, 2024, 1, 1, dailyCompounding);
                
                assertNotNull(emiLoan, "EMI loan should be created successfully");
                
            } catch (Exception e) {
                fail("Failed to create EMI loan: " + e.getMessage());
            }
        }

        @Test
        @DisplayName("Should simulate fixed tenure EMI loan correctly")
        void shouldSimulateFixedTenureEMILoan() {
            try {
                Class<?> loanSimulatorClass = Class.forName("LoanSimulator");
                Class<?> emiLoanClass = null;
                Class<?> compoundingTypeClass = null;
                Class<?> ratePhaseClass = null;
                
                for (Class<?> innerClass : loanSimulatorClass.getDeclaredClasses()) {
                    if (innerClass.getSimpleName().equals("EMILoan")) {
                        emiLoanClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("CompoundingType")) {
                        compoundingTypeClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("RatePhase")) {
                        ratePhaseClass = innerClass;
                    }
                }
                
                Object dailyCompounding = compoundingTypeClass.getField("DAILY").get(null);
                
                // Create EMI loan
                Object emiLoan = emiLoanClass.getConstructor(double.class, int.class, int.class, int.class, int.class, compoundingTypeClass)
                    .newInstance(100000.0, 12, 2024, 1, 1, dailyCompounding);
                
                // Create rate phase
                Object ratePhase = ratePhaseClass.getConstructor(int.class, double.class, int.class, int.class, double.class)
                    .newInstance(12, 10.0, 0, 0, 0.0);
                
                // Add phase to loan
                emiLoanClass.getMethod("addPhase", ratePhaseClass).invoke(emiLoan, ratePhase);
                
                // Simulate loan
                emiLoanClass.getMethod("simulate").invoke(emiLoan);
                
                String output = outputStream.toString();
                assertTrue(output.contains("Phase 1"), "Should show phase information");
                assertTrue(output.contains("EMI"), "Should show EMI calculations");
                
            } catch (Exception e) {
                fail("Failed to simulate EMI loan: " + e.getMessage());
            }
        }

        @Test
        @DisplayName("Should handle disbursals correctly")
        void shouldHandleDisbursalsCorrectly() {
            try {
                Class<?> loanSimulatorClass = Class.forName("LoanSimulator");
                Class<?> emiLoanClass = null;
                Class<?> compoundingTypeClass = null;
                Class<?> ratePhaseClass = null;
                Class<?> disbursalClass = null;
                
                for (Class<?> innerClass : loanSimulatorClass.getDeclaredClasses()) {
                    if (innerClass.getSimpleName().equals("EMILoan")) {
                        emiLoanClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("CompoundingType")) {
                        compoundingTypeClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("RatePhase")) {
                        ratePhaseClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("Disbursal")) {
                        disbursalClass = innerClass;
                    }
                }
                
                Object dailyCompounding = compoundingTypeClass.getField("DAILY").get(null);
                
                // Create EMI loan
                Object emiLoan = emiLoanClass.getConstructor(double.class, int.class, int.class, int.class, int.class, compoundingTypeClass)
                    .newInstance(100000.0, 12, 2024, 1, 1, dailyCompounding);
                
                // Create disbursal
                Object disbursal = disbursalClass.getConstructor(double.class, int.class, int.class)
                    .newInstance(50000.0, 2024, 2);
                
                // Add disbursal to loan
                emiLoanClass.getMethod("addDisbursal", disbursalClass).invoke(emiLoan, disbursal);
                
                // Create rate phase
                Object ratePhase = ratePhaseClass.getConstructor(int.class, double.class, int.class, int.class, double.class)
                    .newInstance(12, 10.0, 0, 0, 0.0);
                
                emiLoanClass.getMethod("addPhase", ratePhaseClass).invoke(emiLoan, ratePhase);
                
                // Simulate loan
                emiLoanClass.getMethod("simulate").invoke(emiLoan);
                
                String output = outputStream.toString();
                assertTrue(output.contains("Pre-EMI") || output.contains("Disbursal"), 
                    "Should show disbursal or pre-EMI information");
                
            } catch (Exception e) {
                fail("Failed to test disbursals: " + e.getMessage());
            }
        }
    }

    @Nested
    @DisplayName("Bullet Loan Tests")
    class BulletLoanTests {

        @Test
        @DisplayName("Should simulate bullet loan correctly")
        void shouldSimulateBulletLoan() {
            try {
                Class<?> loanSimulatorClass = Class.forName("LoanSimulator");
                Class<?> bulletLoanClass = null;
                Class<?> compoundingTypeClass = null;
                Class<?> ratePhaseClass = null;
                
                for (Class<?> innerClass : loanSimulatorClass.getDeclaredClasses()) {
                    if (innerClass.getSimpleName().equals("BulletLoan")) {
                        bulletLoanClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("CompoundingType")) {
                        compoundingTypeClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("RatePhase")) {
                        ratePhaseClass = innerClass;
                    }
                }
                
                Object dailyCompounding = compoundingTypeClass.getField("DAILY").get(null);
                
                // Create bullet loan
                Object bulletLoan = bulletLoanClass.getConstructor(double.class, int.class, int.class, int.class, compoundingTypeClass)
                    .newInstance(100000.0, 12, 2024, 1, dailyCompounding);
                
                // Create rate phase
                Object ratePhase = ratePhaseClass.getConstructor(int.class, double.class, int.class, int.class, double.class)
                    .newInstance(12, 10.0, 0, 0, 0.0);
                
                bulletLoanClass.getMethod("addPhase", ratePhaseClass).invoke(bulletLoan, ratePhase);
                
                // Simulate loan
                bulletLoanClass.getMethod("simulate").invoke(bulletLoan);
                
                String output = outputStream.toString();
                assertTrue(output.contains("Interest") && output.contains("Outstanding"), 
                    "Should show interest calculations and outstanding balance");
                assertTrue(output.contains("Final Bullet Payment"), 
                    "Should show final bullet payment");
                
            } catch (Exception e) {
                fail("Failed to simulate bullet loan: " + e.getMessage());
            }
        }
    }

    @Nested
    @DisplayName("Balloon Loan Tests")
    class BalloonLoanTests {

        @Test
        @DisplayName("Should simulate balloon loan correctly")
        void shouldSimulateBalloonLoan() {
            try {
                Class<?> loanSimulatorClass = Class.forName("LoanSimulator");
                Class<?> balloonLoanClass = null;
                Class<?> compoundingTypeClass = null;
                Class<?> ratePhaseClass = null;
                
                for (Class<?> innerClass : loanSimulatorClass.getDeclaredClasses()) {
                    if (innerClass.getSimpleName().equals("BalloonLoan")) {
                        balloonLoanClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("CompoundingType")) {
                        compoundingTypeClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("RatePhase")) {
                        ratePhaseClass = innerClass;
                    }
                }
                
                Object dailyCompounding = compoundingTypeClass.getField("DAILY").get(null);
                
                // Create balloon loan with 30% balloon
                Object balloonLoan = balloonLoanClass.getConstructor(double.class, int.class, int.class, int.class, double.class, compoundingTypeClass)
                    .newInstance(100000.0, 12, 2024, 1, 30.0, dailyCompounding);
                
                // Create rate phase
                Object ratePhase = ratePhaseClass.getConstructor(int.class, double.class, int.class, int.class, double.class)
                    .newInstance(12, 10.0, 0, 0, 0.0);
                
                balloonLoanClass.getMethod("addPhase", ratePhaseClass).invoke(balloonLoan, ratePhase);
                
                // Simulate loan
                balloonLoanClass.getMethod("simulate").invoke(balloonLoan);
                
                String output = outputStream.toString();
                assertTrue(output.contains("Payment") && output.contains("Interest"), 
                    "Should show payment and interest calculations");
                assertTrue(output.contains("Balloon Payment"), 
                    "Should show balloon payment information");
                
            } catch (Exception e) {
                fail("Failed to simulate balloon loan: " + e.getMessage());
            }
        }
    }

    @Nested
    @DisplayName("Moratorium Tests")
    class MoratoriumTests {

        @Test
        @DisplayName("Should handle moratorium correctly")
        void shouldHandleMoratorium() {
            try {
                Class<?> loanSimulatorClass = Class.forName("LoanSimulator");
                Class<?> emiLoanClass = null;
                Class<?> compoundingTypeClass = null;
                Class<?> ratePhaseClass = null;
                
                for (Class<?> innerClass : loanSimulatorClass.getDeclaredClasses()) {
                    if (innerClass.getSimpleName().equals("EMILoan")) {
                        emiLoanClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("CompoundingType")) {
                        compoundingTypeClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("RatePhase")) {
                        ratePhaseClass = innerClass;
                    }
                }
                
                Object dailyCompounding = compoundingTypeClass.getField("DAILY").get(null);
                
                // Create EMI loan
                Object emiLoan = emiLoanClass.getConstructor(double.class, int.class, int.class, int.class, int.class, compoundingTypeClass)
                    .newInstance(100000.0, 12, 2024, 1, 1, dailyCompounding);
                
                // Create rate phase with moratorium (3 months, interest-only)
                Object ratePhase = ratePhaseClass.getConstructor(int.class, double.class, int.class, int.class, double.class)
                    .newInstance(12, 10.0, 3, 3, 0.0);
                
                emiLoanClass.getMethod("addPhase", ratePhaseClass).invoke(emiLoan, ratePhase);
                
                // Simulate loan
                emiLoanClass.getMethod("simulate").invoke(emiLoan);
                
                String output = outputStream.toString();
                assertTrue(output.contains("Moratorium"), 
                    "Should show moratorium information");
                
            } catch (Exception e) {
                fail("Failed to test moratorium: " + e.getMessage());
            }
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle empty phases gracefully")
        void shouldHandleEmptyPhases() {
            try {
                Class<?> loanSimulatorClass = Class.forName("LoanSimulator");
                Class<?> emiLoanClass = null;
                Class<?> compoundingTypeClass = null;
                
                for (Class<?> innerClass : loanSimulatorClass.getDeclaredClasses()) {
                    if (innerClass.getSimpleName().equals("EMILoan")) {
                        emiLoanClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("CompoundingType")) {
                        compoundingTypeClass = innerClass;
                    }
                }
                
                Object dailyCompounding = compoundingTypeClass.getField("DAILY").get(null);
                
                // Create EMI loan without phases
                Object emiLoan = emiLoanClass.getConstructor(double.class, int.class, int.class, int.class, int.class, compoundingTypeClass)
                    .newInstance(100000.0, 12, 2024, 1, 1, dailyCompounding);
                
                // Simulate loan without phases
                emiLoanClass.getMethod("simulate").invoke(emiLoan);
                
                String output = outputStream.toString();
                assertTrue(output.contains("Error") || output.contains("No rate phases"), 
                    "Should show error message for missing phases");
                
            } catch (Exception e) {
                fail("Failed to test empty phases: " + e.getMessage());
            }
        }

        @Test
        @DisplayName("Should handle high interest rates")
        void shouldHandleHighInterestRates() {
            try {
                Class<?> loanSimulatorClass = Class.forName("LoanSimulator");
                Class<?> emiLoanClass = null;
                Class<?> compoundingTypeClass = null;
                Class<?> ratePhaseClass = null;
                
                for (Class<?> innerClass : loanSimulatorClass.getDeclaredClasses()) {
                    if (innerClass.getSimpleName().equals("EMILoan")) {
                        emiLoanClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("CompoundingType")) {
                        compoundingTypeClass = innerClass;
                    } else if (innerClass.getSimpleName().equals("RatePhase")) {
                        ratePhaseClass = innerClass;
                    }
                }
                
                Object dailyCompounding = compoundingTypeClass.getField("DAILY").get(null);
                
                // Create EMI loan
                Object emiLoan = emiLoanClass.getConstructor(double.class, int.class, int.class, int.class, int.class, compoundingTypeClass)
                    .newInstance(100000.0, 12, 2024, 1, 1, dailyCompounding);
                
                // Create rate phase with high interest rate (25%)
                Object ratePhase = ratePhaseClass.getConstructor(int.class, double.class, int.class, int.class, double.class)
                    .newInstance(12, 25.0, 0, 0, 0.0);
                
                emiLoanClass.getMethod("addPhase", ratePhaseClass).invoke(emiLoan, ratePhase);
                
                // Simulate loan
                emiLoanClass.getMethod("simulate").invoke(emiLoan);
                
                String output = outputStream.toString();
                assertFalse(output.contains("Error") || output.contains("Exception"), 
                    "Should handle high interest rates without errors");
                
            } catch (Exception e) {
                fail("Failed to test high interest rates: " + e.getMessage());
            }
        }
    }
}

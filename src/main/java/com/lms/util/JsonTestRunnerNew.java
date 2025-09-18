package com.lms.util;

import com.lms.model.*;
import com.lms.model.json.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.util.*;

/**
 * Refactored JSON test runner using Jackson ObjectMapper for cleaner parsing
 */
public class JsonTestRunnerNew {
    
    private static final String JSON_TEST_DIR = "src/test/resources/json-tests/";
    private final ObjectMapper objectMapper = new ObjectMapper();
    private int totalTests = 0;
    private int passedTests = 0;
    private int failedTests = 0;
    private List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        JsonTestRunnerNew runner = new JsonTestRunnerNew();
        
        if (args.length == 0) {
            System.out.println("Running all JSON test files...");
            runner.runAllTests();
        } else {
            String testFile = args[0];
            System.out.println("Running tests from: " + testFile);
            runner.runTestFile(testFile);
        }
        
        runner.printSummary();
    }

    public void runAllTests() {
        try {
            File testDir = new File(JSON_TEST_DIR);
            if (!testDir.exists()) {
                System.err.println("Test directory not found: " + JSON_TEST_DIR);
                return;
            }

            File[] jsonFiles = testDir.listFiles((dir, name) -> name.endsWith(".json"));
            if (jsonFiles == null || jsonFiles.length == 0) {
                System.out.println("No JSON test files found in " + JSON_TEST_DIR);
                return;
            }

            for (File file : jsonFiles) {
                runTestFile(file.getName());
            }
        } catch (Exception e) {
            System.err.println("Error running tests: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void runTestFile(String fileName) {
        try {
            String filePath = JSON_TEST_DIR + fileName;
            File file = new File(filePath);
            
            if (!file.exists()) {
                System.err.println("Test file not found: " + filePath);
                return;
            }

            // Parse JSON using Jackson ObjectMapper
            TestSuite testSuite = objectMapper.readValue(file, TestSuite.class);
            
            System.out.println("\n" + "==================================================");
            System.out.println("Running tests from: " + fileName);
            System.out.println("==================================================");
            
            for (TestCase testCase : testSuite.getTests()) {
                runSingleTest(testCase);
            }
            
        } catch (Exception e) {
            System.err.println("Error parsing test file " + fileName + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void runSingleTest(TestCase testCase) {
        totalTests++;
        System.out.printf("Running: %s - %s... ", testCase.getTestName(), testCase.getDescription());
        
        try {
            // Create loan based on type
            Loan loan = createLoan(testCase);
            
            // Add rate phases
            for (RatePhaseJson ratePhaseJson : testCase.getRatePhases()) {
                RatePhase ratePhase = new RatePhase(
                    ratePhaseJson.getMonths(),
                    ratePhaseJson.getAnnualRate(),
                    ratePhaseJson.getMoratoriumMonths(),
                    ratePhaseJson.getMoratoriumType(),
                    ratePhaseJson.getPartialEMI()
                );
                
                // Set disbursement fields if specified
                if (ratePhaseJson.getDisbursed()) {
                    ratePhase.setDisbursed(true);
                    ratePhase.setDisbursedAmount(ratePhaseJson.getDisbursedAmount());
                    ratePhase.setFinalDisbursement(ratePhaseJson.getFinalDisbursement());
                    
                    // Set disbursal date fields for broken period interest calculation
                    ratePhase.setDisbursalDay(ratePhaseJson.getDisbursalDay());
                    ratePhase.setDisbursalMonth(ratePhaseJson.getDisbursalMonth());
                    ratePhase.setDisbursalYear(ratePhaseJson.getDisbursalYear());
                }
                
                loan.addPhase(ratePhase);
            }
            
            // Run simulation
            loan.simulate();
            
            // Validate results
            boolean testPassed = validateResults(loan, testCase.getExpectedResults());
            
            if (testPassed) {
                passedTests++;
                System.out.println("PASSED");
            } else {
                failedTests++;
                System.out.println("FAILED");
                failures.add(testCase.getTestName());
            }
            
        } catch (Exception e) {
            failedTests++;
            System.out.println("ERROR: " + e.getMessage());
            failures.add(testCase.getTestName() + " (Error: " + e.getMessage() + ")");
        }
    }

    private Loan createLoan(TestCase testCase) {
        // Parse compounding frequency, default to DAILY if not specified
        String freqStr = testCase.getCompoundingFrequency() != null ? 
                        testCase.getCompoundingFrequency().toUpperCase() : "DAILY";
        CompoundingFrequency frequency = CompoundingFrequency.valueOf(freqStr);
        
        switch (testCase.getLoanType().toUpperCase()) {
            case "EMI":
                EMILoan emiLoan = new EMILoan(
                    testCase.getPrincipal(),
                    testCase.getTotalMonths(),
                    testCase.getStartYear(),
                    testCase.getStartMonth(),
                    frequency
                );
                if (testCase.getOption() != null) {
                    emiLoan.setOption(testCase.getOption());
                }
                return emiLoan;
                
            case "BULLET":
                return new BulletLoan(
                    testCase.getPrincipal(),
                    testCase.getTotalMonths(),
                    testCase.getStartYear(),
                    testCase.getStartMonth(),
                    frequency
                );
                
            case "BALLOON":
                return new BalloonLoan(
                    testCase.getPrincipal(),
                    testCase.getTotalMonths(),
                    testCase.getStartYear(),
                    testCase.getStartMonth(),
                    testCase.getBalloonPct() != null ? testCase.getBalloonPct() : 0.0,
                    frequency
                );
            default:
                throw new IllegalArgumentException("Unknown loan type: " + testCase.getLoanType());
        }
    }

    private boolean validateResults(Loan loan, ExpectedResults expected) {
        boolean allPassed = true;
        
        // Get loan summary based on loan type
        LoanSummary summary = null;
        if (loan instanceof BalloonLoan) {
            summary = ((BalloonLoan) loan).getLoanSummary();
        } else if (loan instanceof BulletLoan) {
            summary = ((BulletLoan) loan).getLoanSummary();
        } else if (loan instanceof EMILoan) {
            summary = ((EMILoan) loan).getLoanSummary();
        }
        
        if (summary == null) {
            System.out.println("Warning: No loan summary available for validation");
            return true; // Skip validation if no summary
        }
        
        // Validate schedule size
        if (expected.getScheduleSize() != null) {
            int actualSize = 0;
            if (loan instanceof BalloonLoan) {
                actualSize = ((BalloonLoan) loan).getAmortizationSchedule().size();
            } else if (loan instanceof BulletLoan) {
                actualSize = ((BulletLoan) loan).getAmortizationSchedule().size();
            } else if (loan instanceof EMILoan) {
                actualSize = ((EMILoan) loan).getAmortizationSchedule().size();
            }
            
            if (actualSize != expected.getScheduleSize()) {
                System.out.printf("Schedule size mismatch: expected %d, got %d\n", 
                    expected.getScheduleSize(), actualSize);
                allPassed = false;
            }
        }
        
        // Validate total interest
        if (expected.getTotalInterest() != null) {
            if (!expected.getTotalInterest().isWithinTolerance(summary.getTotalInterestPaid())) {
                System.out.printf("Total interest mismatch: expected %.2f, got %.2f\n", 
                    expected.getTotalInterest().getValue(), summary.getTotalInterestPaid());
                allPassed = false;
            }
        }
        
        // Validate total principal
        if (expected.getTotalPrincipal() != null) {
            if (!expected.getTotalPrincipal().isWithinTolerance(summary.getTotalPrincipalPaid())) {
                System.out.printf("Total principal mismatch: expected %.2f, got %.2f\n", 
                    expected.getTotalPrincipal().getValue(), summary.getTotalPrincipalPaid());
                allPassed = false;
            }
        }
        
        // Validate balloon payment
        if (expected.getBalloonPayment() != null) {
            if (!expected.getBalloonPayment().isWithinTolerance(summary.getBalloonPayment())) {
                System.out.printf("Balloon payment mismatch: expected %.2f, got %.2f\n", 
                    expected.getBalloonPayment().getValue(), summary.getBalloonPayment());
                allPassed = false;
            }
        }
        
        // Validate total amount
        if (expected.getTotalAmount() != null) {
            if (!expected.getTotalAmount().isWithinTolerance(summary.getTotalAmountPaid())) {
                System.out.printf("Total amount mismatch: expected %.2f, got %.2f\n", 
                    expected.getTotalAmount().getValue(), summary.getTotalAmountPaid());
                allPassed = false;
            }
        }
        
        // Validate final bullet payment for bullet loans
        if (expected.getFinalBulletPayment() != null && loan instanceof BulletLoan) {
            double finalPayment = ((BulletLoan) loan).getFinalBulletPayment();
            if (!expected.getFinalBulletPayment().isWithinTolerance(finalPayment)) {
                System.out.printf("Final bullet payment mismatch: expected %.2f, got %.2f\n", 
                    expected.getFinalBulletPayment().getValue(), finalPayment);
                allPassed = false;
            }
        }
        
        return allPassed;
    }

    public void printSummary() {
        System.out.println("\n" + "==================================================");
        System.out.println("TEST SUMMARY");
        System.out.println("==================================================");
        System.out.println("Total Tests: " + totalTests);
        System.out.println("Passed: " + passedTests);
        System.out.println("Failed: " + failedTests);
        
        if (failedTests > 0) {
            System.out.println("\nFailed Tests:");
            for (String failure : failures) {
                System.out.println("- " + failure);
            }
        } else {
            System.out.println("\n🎉 All tests passed!");
        }
    }
}

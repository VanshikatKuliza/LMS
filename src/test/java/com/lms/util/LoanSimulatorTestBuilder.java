package com.lms.util;

import com.lms.model.CompoundingFrequency;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Test builder utility for creating loan instances compatible with the unified LoanSimulator classes.
 * This builder uses reflection to work with inner classes from LoanSimulator.
 */
public class LoanSimulatorTestBuilder {
    
    // Helper method to get LoanSimulator class
    private static Class<?> getLoanSimulatorClass() {
        try {
            return Class.forName("com.lms.simulator.LoanSimulator");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("LoanSimulator class not found", e);
        }
    }
    
    // Helper method to get inner class
    private static Class<?> getInnerClass(String className) {
        try {
            return Class.forName("com.lms.simulator.LoanSimulator$" + className);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Inner class " + className + " not found", e);
        }
    }
    
    /**
     * Creates an EMI loan instance using reflection
     */
    public static Object createEMILoan(double principal, int totalMonths, int startYear, int startMonth, CompoundingFrequency frequency) {
        try {
            Class<?> emiLoanClass = getInnerClass("EMILoan");
            Constructor<?> constructor = emiLoanClass.getDeclaredConstructor(double.class, int.class, int.class, int.class, CompoundingFrequency.class);
            constructor.setAccessible(true);
            return constructor.newInstance(principal, totalMonths, startYear, startMonth, frequency);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create EMI loan", e);
        }
    }
    
    /**
     * Creates a Bullet loan instance using reflection
     */
    public static Object createBulletLoan(double principal, int totalMonths, int startYear, int startMonth, CompoundingFrequency frequency) {
        try {
            Class<?> bulletLoanClass = getInnerClass("BulletLoan");
            Constructor<?> constructor = bulletLoanClass.getDeclaredConstructor(double.class, int.class, int.class, int.class, CompoundingFrequency.class);
            constructor.setAccessible(true);
            return constructor.newInstance(principal, totalMonths, startYear, startMonth, frequency);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Bullet loan", e);
        }
    }
    
    /**
     * Creates a Balloon loan instance using reflection
     */
    public static Object createBalloonLoan(double principal, int totalMonths, int startYear, int startMonth, double balloonPercentage, CompoundingFrequency frequency) {
        try {
            Class<?> balloonLoanClass = getInnerClass("BalloonLoan");
            Constructor<?> constructor = balloonLoanClass.getDeclaredConstructor(double.class, int.class, int.class, int.class, double.class, CompoundingFrequency.class);
            constructor.setAccessible(true);
            return constructor.newInstance(principal, totalMonths, startYear, startMonth, balloonPercentage, frequency);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Balloon loan", e);
        }
    }
    
    /**
     * Creates a RatePhase instance using reflection
     */
    public static Object createRatePhase(int months, double annualRate, int moratoriumMonths, int moratoriumType, double partialEMI) {
        try {
            Class<?> ratePhaseClass = getInnerClass("RatePhase");
            Constructor<?> constructor = ratePhaseClass.getDeclaredConstructor(int.class, double.class, int.class, int.class, double.class);
            constructor.setAccessible(true);
            return constructor.newInstance(months, annualRate, moratoriumMonths, moratoriumType, partialEMI);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create RatePhase", e);
        }
    }
    
    /**
     * Creates a Disbursal instance using reflection
     */
    public static Object createDisbursal(double amount, int year, int month) {
        try {
            Class<?> disbursalClass = getInnerClass("Disbursal");
            Constructor<?> constructor = disbursalClass.getDeclaredConstructor(double.class, int.class, int.class);
            constructor.setAccessible(true);
            return constructor.newInstance(amount, year, month);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Disbursal", e);
        }
    }
    
    /**
     * Adds a rate phase to a loan using reflection
     */
    public static void addPhase(Object loan, Object ratePhase) {
        try {
            Method addPhaseMethod = loan.getClass().getMethod("addPhase", getInnerClass("RatePhase"));
            addPhaseMethod.invoke(loan, ratePhase);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add phase to loan", e);
        }
    }
    
    /**
     * Adds a disbursal to a loan using reflection
     */
    public static void addDisbursal(Object loan, Object disbursal) {
        try {
            Method addDisbursalMethod = loan.getClass().getMethod("addDisbursal", getInnerClass("Disbursal"));
            addDisbursalMethod.invoke(loan, disbursal);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add disbursal to loan", e);
        }
    }
    
    /**
     * Sets the option for EMI loans using reflection
     */
    public static void setOption(Object emiLoan, int option) {
        try {
            Method setOptionMethod = emiLoan.getClass().getMethod("setOption", int.class);
            setOptionMethod.invoke(emiLoan, option);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set option on EMI loan", e);
        }
    }
    
    /**
     * Simulates a loan using reflection
     */
    public static void simulate(Object loan) {
        try {
            Method simulateMethod = loan.getClass().getMethod("simulate");
            simulateMethod.invoke(loan);
        } catch (Exception e) {
            throw new RuntimeException("Failed to simulate loan", e);
        }
    }
    
    /**
     * Gets loan summary using reflection
     */
    public static Object getLoanSummary(Object loan) {
        try {
            Method getLoanSummaryMethod = loan.getClass().getMethod("getLoanSummary");
            return getLoanSummaryMethod.invoke(loan);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get loan summary", e);
        }
    }
    
    // Common test scenarios
    public static Object standardRatePhase() {
        return createRatePhase(12, 10.0, 0, 0, 0.0);
    }
    
    public static Object highRatePhase() {
        return createRatePhase(12, 15.0, 0, 0, 0.0);
    }
    
    public static Object lowRatePhase() {
        return createRatePhase(12, 5.0, 0, 0, 0.0);
    }
    
    // Utility method to capture console output during simulation
    public static String captureSimulationOutput(Object loan) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
        
        try {
            simulate(loan);
            return outputStream.toString();
        } finally {
            System.setOut(originalOut);
        }
    }
}

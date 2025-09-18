package com.lms.model;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class EMILoan extends Loan {
    private static final double EPSILON = 1e-10;

    private int option; // 1 = Fixed Tenure, 2 = Fixed EMI
    private List<AmortizationEntry> amortizationSchedule;
    private LoanSummary loanSummary;

    // ✅ Track cumulative disbursement across all phases
    private double cumulativeDisbursed;
    
    // ✅ Broken period interest tracking
    private double totalBrokenPeriodInterest;
    private double brokenPeriodAddedToFirstEMI;

    public EMILoan(double principal, int totalMonths, int startYear, int startMonth, CompoundingFrequency compoundingFrequency) {
        super(principal, totalMonths, startYear, startMonth, compoundingFrequency);
        this.amortizationSchedule = new ArrayList<>();
        this.loanSummary = new LoanSummary();
    }
    
    public EMILoan(double principal, int totalMonths, int startYear, int startMonth, int startDay, CompoundingFrequency compoundingFrequency) {
        super(principal, totalMonths, startYear, startMonth, startDay, compoundingFrequency);
        this.amortizationSchedule = new ArrayList<>();
        this.loanSummary = new LoanSummary();
    }

    // Backward compatibility constructor
    public EMILoan(double principal, int totalMonths, int startYear, int startMonth) {
        this(principal, totalMonths, startYear, startMonth, CompoundingFrequency.DAILY);
    }

    @Override
    public void simulate() {
        amortizationSchedule.clear();
        cumulativeDisbursed = 0.0;
        totalBrokenPeriodInterest = 0.0;
        brokenPeriodAddedToFirstEMI = 0.0;
        loanSummary = new LoanSummary();
        
        // Check if this is a Pre-EMI loan (has disbursements)
        boolean hasActualDisbursals = phases.stream().anyMatch(p -> p.isDisbursed() && p.getDisbursedAmount() > 0);
        
        // For Pre-EMI loans, start with 0 balance and build up through disbursements
        // For regular loans, start with full principal
        double outstanding = hasActualDisbursals ? 0.0 : principal;
        
        if (!hasActualDisbursals) {
            cumulativeDisbursed = principal; // fully disbursed from start
        }

        int monthsPassed = 0;
        int currentYear = startYear, currentMonth = startMonth;
        double fixedEMI = -1;

        // Option 2: Fixed EMI for simple loans
        if (option == 2 && !hasActualDisbursals) {
            fixedEMI = findEMI(principal, phases.get(0).getAnnualRate(), totalMonths, currentYear, currentMonth);
            System.out.printf("Initial Fixed EMI = %.2f\n", fixedEMI);
        }

        // Calculate broken period interest for all disbursements
        calculateBrokenPeriodInterest();

        for (int i = 0; i < phases.size(); i++) {
            RatePhase phase = phases.get(i);
            System.out.println("\n--- Phase " + (i + 1) + " ---");

            int phaseMonths = phase.getMonths();
            if (phaseMonths <= 0) continue;

            int yearBeforePhase = currentYear;
            int monthBeforePhase = currentMonth;

            // ✅ Fixed Tenure
            if (option == 1) {
                int remainingMonths = totalMonths - monthsPassed;
                double emi;

                // If final disbursement happens this phase, compute EMI on full principal
                if (phase.isDisbursed() && phase.getDisbursedAmount() > 0 &&
                        (cumulativeDisbursed + phase.getDisbursedAmount() >= principal - EPSILON)) {
                    emi = findEMI(principal, phase.getAnnualRate(), remainingMonths, currentYear, currentMonth);
                } else {
                    emi = findEMI(outstanding, phase.getAnnualRate(), remainingMonths, currentYear, currentMonth);
                }

                System.out.printf("Calculated EMI for Phase %d = %.2f\n", i + 1, emi);
                outstanding = simulatePhase(outstanding, emi, phase.getAnnualRate(), phaseMonths, currentYear, currentMonth, phase);
            }
            // ✅ Fixed EMI
            else {
                boolean willBeFullyDisbursedThisPhase =
                        phase.isDisbursed() && phase.getDisbursedAmount() > 0 &&
                        (cumulativeDisbursed + phase.getDisbursedAmount() >= principal - EPSILON);

                if (option == 2 && !hasActualDisbursals) {
                    fixedEMI = findEMI(principal, phases.get(0).getAnnualRate(), totalMonths, currentYear, currentMonth);
                }

                if (fixedEMI < 0 && willBeFullyDisbursedThisPhase) {
                    double balanceAfterDisbursement = outstanding + phase.getDisbursedAmount();
                    int remainingMonths = totalMonths - monthsPassed;
                    fixedEMI = findEMI(balanceAfterDisbursement, phase.getAnnualRate(), remainingMonths, currentYear, currentMonth);
                    System.out.printf("Fixed EMI calculated = %.2f\n", fixedEMI);
                }

                outstanding = simulatePhase(outstanding, fixedEMI, phase.getAnnualRate(), phaseMonths, currentYear, currentMonth, phase);

                if (i == phases.size() - 1 && cumulativeDisbursed >= principal && fixedEMI > 0) {
                    int newTenure = findTenure(outstanding, fixedEMI, phase.getAnnualRate(), currentYear, currentMonth);
                    System.out.printf("New Tenure required = %d months\n", monthsPassed + newTenure);
                }
            }

            // Advance phase months
            currentMonth = monthBeforePhase;
            currentYear = yearBeforePhase;
            for (int m = 0; m < phaseMonths; m++) {
                currentMonth++;
                if (currentMonth > 12) { currentMonth = 1; currentYear++; }
            }
            monthsPassed += phaseMonths;

            System.out.printf("Outstanding after Phase %d = %.2f\n", i + 1, outstanding);
        }

        calculateAndStoreSummary();
        printAmortizationSchedule();
    }

    private double applyMoratorium(double balance, RatePhase phase, int year, int month) {
        double currentBalance = balance;
        int currentYear = year;
        int currentMonth = month;

        for (int m = 0; m < phase.getMoratoriumMonths(); m++) {
            int daysInMonth = YearMonth.of(currentYear, currentMonth).lengthOfMonth();
            double interest = currentBalance * getPeriodicRate(phase.getAnnualRate(), daysInMonth);

            switch (phase.getMoratoriumType()) {
                case 1: currentBalance += interest; break; // full moratorium
                case 2: currentBalance += interest - phase.getPartialEMI(); break;
                case 3: break; // waived
                default: currentBalance += interest;
            }

            currentMonth++;
            if (currentMonth > 12) { currentMonth = 1; currentYear++; }
        }
        System.out.printf("Outstanding after Moratorium = %.2f\n", currentBalance);
        return currentBalance;
    }

    private double simulatePhase(double balance, double emi, double annualRate,
                                 int months, int year, int month, RatePhase phase) {

        double remainingBalance = balance;
        boolean isFirstEMIMonth = (amortizationSchedule.isEmpty() || 
                                  amortizationSchedule.stream().noneMatch(entry -> 
                                      entry.getPrincipalPayment() > 0 || entry.getEmiPayment() > brokenPeriodAddedToFirstEMI));

        // Handle disbursal
        if (phase.isDisbursed() && phase.getDisbursedAmount() > 0) {
            double disbursedThisPhase = phase.getDisbursedAmount();
            cumulativeDisbursed += disbursedThisPhase;

            if (cumulativeDisbursed >= principal - EPSILON) {
                remainingBalance = balance + disbursedThisPhase; // carry accrued balance
            } else {
                remainingBalance = cumulativeDisbursed;
            }
        } else if (phases.stream().anyMatch(p -> p.isDisbursed() && p.getDisbursedAmount() > 0)) {
            if (cumulativeDisbursed >= principal - EPSILON) {
                remainingBalance = balance; // carry forward
            } else {
                remainingBalance = cumulativeDisbursed;
            }
        }

        for (int m = 0; m < months; m++) {
            double openingBalance = remainingBalance;
            int daysInMonth = YearMonth.of(year, month).lengthOfMonth();
            double periodicRate = getPeriodicRate(annualRate, daysInMonth);

            boolean inPreEmi = phases.stream().anyMatch(p -> p.isDisbursed() && p.getDisbursedAmount() > 0)
                                   && (cumulativeDisbursed < principal - EPSILON);

            // Check if current month is in moratorium period
            boolean inMoratorium = (phase.getMoratoriumMonths() > 0 && m < phase.getMoratoriumMonths());

            double monthlyInterest;
            double principalPayment = 0.0;
            double emiPayment;

            if (inPreEmi) {
                monthlyInterest = cumulativeDisbursed * periodicRate;
                emiPayment = monthlyInterest;
                remainingBalance = cumulativeDisbursed;
                loanSummary.setPreEmiInterestPaid(loanSummary.getPreEmiInterestPaid() + monthlyInterest);
            } else if (inMoratorium) {
                // Handle moratorium period EMI calculations
                monthlyInterest = openingBalance * periodicRate;
                
                switch (phase.getMoratoriumType()) {
                    case 0: // EMI deferment - no payment, interest capitalized
                        emiPayment = 0.0;
                        principalPayment = 0.0;
                        remainingBalance = openingBalance + monthlyInterest;
                        break;
                    case 1: // Interest-only moratorium
                        emiPayment = monthlyInterest;
                        principalPayment = 0.0;
                        remainingBalance = openingBalance;
                        break;
                    case 2: // Partial EMI payment
                        emiPayment = phase.getPartialEMI();
                        principalPayment = Math.max(0, emiPayment - monthlyInterest);
                        if (principalPayment > openingBalance) {
                            principalPayment = openingBalance;
                            emiPayment = principalPayment + monthlyInterest;
                        }
                        remainingBalance = openingBalance - principalPayment;
                        break;
                    default: // Default to interest-only
                        emiPayment = monthlyInterest;
                        principalPayment = 0.0;
                        remainingBalance = openingBalance;
                }
                loanSummary.setRegularEmiInterestPaid(loanSummary.getRegularEmiInterestPaid() + monthlyInterest);
            } else {
                monthlyInterest = openingBalance * periodicRate;

                if (emi <= 0) {
                    emiPayment = monthlyInterest;
                    remainingBalance = openingBalance;
                } else {
                    emiPayment = emi;
                    
                    // Add broken period interest to first EMI if applicable
                    if (isFirstEMIMonth && brokenPeriodAddedToFirstEMI > 0) {
                        emiPayment += brokenPeriodAddedToFirstEMI;
                        monthlyInterest += brokenPeriodAddedToFirstEMI;
                        isFirstEMIMonth = false; // Mark as processed
                    }
                    
                    principalPayment = Math.max(0, emi - (monthlyInterest - (isFirstEMIMonth ? 0 : brokenPeriodAddedToFirstEMI)));

                    if (principalPayment > openingBalance) {
                        principalPayment = openingBalance;
                        emiPayment = principalPayment + monthlyInterest;
                    }

                    remainingBalance = openingBalance - principalPayment;

                    if (remainingBalance < 1e-6) {
                        principalPayment += remainingBalance;
                        remainingBalance = 0.0;
                        emiPayment = principalPayment + monthlyInterest;
                    }
                }
                loanSummary.setRegularEmiInterestPaid(loanSummary.getRegularEmiInterestPaid() + monthlyInterest);
            }

            String monthStr = String.format("%s %d", java.time.Month.of(month).toString().substring(0, 3), year);
            amortizationSchedule.add(new AmortizationEntry(monthStr, openingBalance, monthlyInterest, principalPayment, emiPayment, remainingBalance));

            month++;
            if (month > 12) { month = 1; year++; }
        }
        return remainingBalance;
    }

    private double findEMI(double balance, double annualRate, int monthsRemaining, int year, int month) {
        if (monthsRemaining <= 0 || balance <= 0) return 0.0;
        if (Math.abs(annualRate) < 1e-6) return balance / monthsRemaining;

        double lo = 0, hi = balance, tol = 0.01; // ✅ corrected upper bound
        while (hi - lo > tol) {
            double mid = (lo + hi) / 2.0;
            double finalBalance = simulateForEMICalculation(balance, mid, annualRate, monthsRemaining, year, month);
            if (finalBalance > 0) lo = mid;
            else hi = mid;
        }
        return (lo + hi) / 2.0;
    }

    private double simulateForEMICalculation(double balance, double emi, double annualRate,
                                             int months, int year, int month) {
        for (int i = 0; i < months; i++) {
            int days = YearMonth.of(year, month).lengthOfMonth();
            double r = getPeriodicRate(annualRate, days);
            balance *= (1 + r);
            balance -= emi;
            month++;
            if (month > 12) { month = 1; year++; }
        }
        return balance;
    }

    private int findTenure(double balance, double emi, double annualRate, int year, int month) {
        int months = 0;
        double remainingBalance = balance;

        while (remainingBalance > EPSILON && months < 1000) {
            int days = YearMonth.of(year, month).lengthOfMonth();
            double r = getPeriodicRate(annualRate, days);

            if (emi <= remainingBalance * r) {
                throw new IllegalArgumentException("EMI too small, loan never closes.");
            }

            double interest = remainingBalance * r;
            double principalPayment = Math.min(emi - interest, remainingBalance);
            remainingBalance -= principalPayment;

            months++;
            month++;
            if (month > 12) { month = 1; year++; }
        }
        return months;
    }

    private void printAmortizationSchedule() {
        System.out.println("\n=== EMI LOAN AMORTIZATION SCHEDULE ===");
        System.out.printf("%-10s %-15s %-12s %-15s %-12s %-15s\n",
                "Month", "Opening Bal", "Interest", "Principal", "EMI", "Closing Bal");
        System.out.println("--------------------------------------------------------------------------------");

        for (AmortizationEntry entry : amortizationSchedule) {
            System.out.printf("%-10s %-15.2f %-12.2f %-15.2f %-12.2f %-15.2f\n",
                    entry.getMonth(), entry.getOpeningBalance(), entry.getInterest(),
                    entry.getPrincipalPayment(), entry.getEmiPayment(), entry.getClosingBalance());
        }

        System.out.println("================================================================================");
        System.out.printf("Total Interest Paid: %.2f\n", loanSummary.getTotalInterestPaid());
        System.out.printf("  Pre-EMI Interest: %.2f\n", loanSummary.getPreEmiInterestPaid());
        System.out.printf("  Regular EMI Interest: %.2f\n", loanSummary.getRegularEmiInterestPaid());
        System.out.printf("Total Principal Paid: %.2f\n", loanSummary.getTotalPrincipalPaid());
        System.out.printf("Total Amount Paid: %.2f\n", loanSummary.getTotalAmountPaid());
        System.out.printf("Original Principal: %.2f\n", principal);
        System.out.println("================================================================================");
    }

    public int getOption() { return option; }
    public void setOption(int option) { this.option = option; }
    public List<AmortizationEntry> getAmortizationSchedule() { return new ArrayList<>(amortizationSchedule); }

    private void calculateAndStoreSummary() {
        double totalInterest = 0.0;
        double totalPrincipal = 0.0;

        for (AmortizationEntry entry : amortizationSchedule) {
            totalInterest += entry.getInterest();
            totalPrincipal += entry.getPrincipalPayment();
        }

        double finalClosing = amortizationSchedule.isEmpty()
                ? principal
                : amortizationSchedule.get(amortizationSchedule.size() - 1).getClosingBalance();

        double reconciledPrincipal = principal - finalClosing;

        totalInterest = Math.round(totalInterest * 100.0) / 100.0;
        totalPrincipal = Math.round(totalPrincipal * 100.0) / 100.0;
        reconciledPrincipal = Math.round(reconciledPrincipal * 100.0) / 100.0;

        if (Math.abs(totalPrincipal - reconciledPrincipal) <= 0.01) {
            totalPrincipal = reconciledPrincipal;
        }

        loanSummary.setTotalInterestPaid(totalInterest);
        loanSummary.setTotalPrincipalPaid(totalPrincipal);
        loanSummary.setBalloonPayment(0.0);
        loanSummary.setTotalAmountPaid(totalPrincipal + totalInterest);

        if (!amortizationSchedule.isEmpty()) {
            amortizationSchedule.get(amortizationSchedule.size() - 1).setLoanSummary(loanSummary);
        }
    }

    public LoanSummary getLoanSummary() { return loanSummary; }

    /**
     * Calculate broken period interest from disbursal date to loan start date
     * Rules: >15 days = upfront payment, <=15 days = add to first EMI
     */
    private void calculateBrokenPeriodInterest() {
        totalBrokenPeriodInterest = 0.0;
        brokenPeriodAddedToFirstEMI = 0.0;
        
        for (RatePhase phase : phases) {
            if (phase.isDisbursed() && phase.getDisbursedAmount() > 0 && 
                phase.getDisbursalYear() > 0) { // Only if disbursal date is specified
                
                double brokenPeriodInterest = calculateBrokenPeriodForPhase(phase);
                totalBrokenPeriodInterest += brokenPeriodInterest;
                
                // Determine BPI display logic - show as separate entry if >15 days
                int daysBetween = calculateDaysBetween(
                    phase.getDisbursalDay(), phase.getDisbursalMonth(), phase.getDisbursalYear(),
                    startDay, startMonth, startYear
                );
                boolean shouldShowAsSeparateEntry = daysBetween > 15;
                
                if (shouldShowAsSeparateEntry) {
                    // Add as upfront payment to amortization schedule
                    String brokenPeriodMonth = String.format("BPI-%s %d", 
                        java.time.Month.of(phase.getDisbursalMonth()).toString().substring(0, 3), 
                        phase.getDisbursalYear());
                    // Constructor: (month, openingBalance, interest, principalPayment, emiPayment, closingBalance)
                    amortizationSchedule.add(new AmortizationEntry(
                        brokenPeriodMonth, 0.0, brokenPeriodInterest, 
                        0.0, brokenPeriodInterest, 0.0));
                } else {
                    // Add to first EMI
                    brokenPeriodAddedToFirstEMI += brokenPeriodInterest;
                }
                
                System.out.printf("Broken Period Interest for Phase: %.2f (%s)\n", 
                    brokenPeriodInterest, shouldShowAsSeparateEntry ? "Separate BPI Entry" : "Added to First EMI");
            }
        }
        
        if (totalBrokenPeriodInterest > 0) {
            System.out.printf("Total Broken Period Interest: %.2f\n", totalBrokenPeriodInterest);
            System.out.printf("Added to First EMI: %.2f\n", brokenPeriodAddedToFirstEMI);
        }
    }
    
    /**
     * Calculate broken period interest for a single phase using simple interest
     */
    private double calculateBrokenPeriodForPhase(RatePhase phase) {
        // BPI is always calculated from disbursal date to loan start date
        int daysBetween = calculateDaysBetween(
            phase.getDisbursalDay(), phase.getDisbursalMonth(), phase.getDisbursalYear(),
            startDay, startMonth, startYear
        );
        
        if (daysBetween <= 0) return 0.0;
        
        // Simple interest calculation: Principal * Rate * Days / 365
        double dailyRate = phase.getAnnualRate() / 365.0 / 100.0;
        double bpiAmount = phase.getDisbursedAmount() * dailyRate * daysBetween;
        
        System.out.printf("BPI Calculation: Principal=%.2f, Rate=%.2f%%, Days=%d, BPI=%.2f\n", 
            phase.getDisbursedAmount(), phase.getAnnualRate(), daysBetween, bpiAmount);
        
        return bpiAmount;
    }
    
    /**
     * Calculate days between two dates
     */
    private int calculateDaysBetween(int fromDay, int fromMonth, int fromYear, 
                                   int toDay, int toMonth, int toYear) {
        try {
            java.time.LocalDate fromDate = java.time.LocalDate.of(fromYear, fromMonth, fromDay);
            java.time.LocalDate toDate = java.time.LocalDate.of(toYear, toMonth, toDay);
            return (int) java.time.temporal.ChronoUnit.DAYS.between(fromDate, toDate);
        } catch (Exception e) {
            return 0; // Invalid date
        }
    }
}

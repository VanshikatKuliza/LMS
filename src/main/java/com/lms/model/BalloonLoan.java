package com.lms.model;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class BalloonLoan extends Loan {
    private double balloonPct; // e.g. 0.3 means 30%
    private List<AmortizationEntry> amortizationSchedule;
    private LoanSummary loanSummary; // Store calculated totals

    public BalloonLoan(double principal, int totalMonths, int startYear, int startMonth,
                      double balloonPaymentPercentage, CompoundingFrequency compoundingFrequency) {
        super(principal, totalMonths, startYear, startMonth, compoundingFrequency);
        this.balloonPct = balloonPaymentPercentage;
        this.amortizationSchedule = new ArrayList<>();
        this.loanSummary = new LoanSummary();
    }

    // Backward compatibility constructor (defaults to DAILY)
    public BalloonLoan(double principal, int totalMonths, int startYear, int startMonth,
                      double balloonPaymentPercentage) {
        this(principal, totalMonths, startYear, startMonth, balloonPaymentPercentage, CompoundingFrequency.DAILY);
    }

    @Override
    public void simulate() {
        double amortizedPrincipal = principal * (1 - balloonPct);
        double balloonPrincipal = principal * balloonPct;
        int year = startYear, month = startMonth;

        // EMI calculated only on amortized portion
        double emi = findEMI(amortizedPrincipal, phases.get(0).getAnnualRate(), totalMonths, year, month);
        double outstanding = amortizedPrincipal;

        System.out.printf("Balloon Loan EMI (excluding balloon) = %.2f\n", emi);

        amortizationSchedule.clear();

        for (RatePhase phase : phases) {
            for (int m = 0; m < phase.getMonths(); m++) {
                double openingBalance = outstanding;
                int days = YearMonth.of(year, month).lengthOfMonth();

                // Interest accrual
                double r = getPeriodicRate(phase.getAnnualRate(), days);
                double interest = outstanding * r;
                outstanding += interest;

                // EMI payment
                double principalPayment = emi - interest;
                outstanding -= emi;

                if (outstanding < 0 && outstanding > -1) outstanding = 0;

                String monthStr = year + "-" + String.format("%02d", month);
                amortizationSchedule.add(new AmortizationEntry(
                    monthStr, openingBalance, interest, principalPayment, emi, outstanding
                ));

                // increment month
                month++;
                if (month > 12) {
                    month = 1;
                    year++;
                }
            }
        }

        double finalPayment = outstanding + balloonPrincipal;
        System.out.printf("Final Balloon Payment = %.2f\n", finalPayment);

        calculateAndStoreSummary(balloonPrincipal);
        printAmortizationSchedule(balloonPrincipal);
    }

    private double findEMI(double balance, double annualRate, int monthsRemaining, int year, int month) {
        double lo = 0, hi = balance * 2, tol = 0.01;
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
            double interest = balance * r;
            balance += interest;
            balance -= emi;
            month++;
            if (month > 12) {
                month = 1;
                year++;
            }
        }
        return balance;
    }

    private void printAmortizationSchedule(double balloonPrincipal) {
        System.out.println("\n=== BALLOON LOAN AMORTIZATION SCHEDULE ===");
        System.out.printf("%-10s %-15s %-12s %-15s %-12s %-15s\n",
            "Month", "Opening Bal", "Interest", "Principal", "EMI", "Closing Bal");
        System.out.println("--------------------------------------------------------------------------------");

        for (AmortizationEntry entry : amortizationSchedule) {
            System.out.printf("%-10s %-15.2f %-12.2f %-15.2f %-12.2f %-15.2f\n",
                entry.getMonth(), entry.getOpeningBalance(), entry.getInterest(),
                entry.getPrincipalPayment(), entry.getEmiPayment(), entry.getClosingBalance());
        }

        // Final balloon payment row
        if (!amortizationSchedule.isEmpty()) {
            AmortizationEntry lastEntry = amortizationSchedule.get(amortizationSchedule.size() - 1);
            double finalPayment = lastEntry.getClosingBalance() + balloonPrincipal;
            System.out.println("--------------------------------------------------------------------------------");
            System.out.printf("%-10s %-15s %-12s %-15.2f %-12s %-15.2f\n",
                "BALLOON", "N/A", "0.00", balloonPrincipal, "0.00", 0.00);
            System.out.printf("Final Payment (Outstanding + Balloon): %.2f\n", finalPayment);
        }

        System.out.println("================================================================================");
        System.out.printf("Total Interest Paid: %.2f\n", loanSummary.getTotalInterestPaid());
        System.out.printf("Total Principal Paid (via EMI): %.2f\n", loanSummary.getTotalPrincipalPaid());
        System.out.printf("Balloon Payment: %.2f\n", loanSummary.getBalloonPayment());
        System.out.printf("Total Amount Paid: %.2f\n", loanSummary.getTotalAmountPaid());
        System.out.println("================================================================================");
    }

    // Getters
    public double getBalloonPct() {
        return balloonPct;
    }

    public List<AmortizationEntry> getAmortizationSchedule() {
        return new ArrayList<>(amortizationSchedule);
    }

    public double getBalloonAmount() {
        return principal * balloonPct;
    }

    public double getFinalBalloonPayment() {
        if (amortizationSchedule.isEmpty()) {
            return principal;
        }
        return amortizationSchedule.get(amortizationSchedule.size() - 1).getClosingBalance() + getBalloonAmount();
    }

    private void calculateAndStoreSummary(double balloonPrincipal) {
        double totalInterest = 0;
        double totalPrincipal = 0;

        for (AmortizationEntry entry : amortizationSchedule) {
            totalInterest += entry.getInterest();
            totalPrincipal += entry.getPrincipalPayment();
        }

        double totalAmountPaid = totalInterest + totalPrincipal + balloonPrincipal;

        loanSummary.setTotalInterestPaid(totalInterest);
        loanSummary.setTotalPrincipalPaid(totalPrincipal);
        loanSummary.setBalloonPayment(balloonPrincipal);
        loanSummary.setTotalAmountPaid(totalAmountPaid);

        if (!amortizationSchedule.isEmpty()) {
            AmortizationEntry lastEntry = amortizationSchedule.get(amortizationSchedule.size() - 1);
            lastEntry.setLoanSummary(loanSummary);
        }
    }

    public LoanSummary getLoanSummary() {
        return loanSummary;
    }
}

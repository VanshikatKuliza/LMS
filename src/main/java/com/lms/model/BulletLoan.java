package com.lms.model;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class BulletLoan extends Loan {
    private List<AmortizationEntry> amortizationSchedule;
    private LoanSummary loanSummary; // Store calculated totals

    public BulletLoan(double principal, int totalMonths, int startYear, int startMonth, CompoundingFrequency compoundingFrequency) {
        super(principal, totalMonths, startYear, startMonth, compoundingFrequency);
        this.amortizationSchedule = new ArrayList<>();
        this.loanSummary = new LoanSummary();
    }

    // Backward compatibility constructor (defaults to DAILY compounding)
    public BulletLoan(double principal, int totalMonths, int startYear, int startMonth) {
        this(principal, totalMonths, startYear, startMonth, CompoundingFrequency.DAILY);
    }

    @Override
    public void simulate() {
        double outstanding = principal;
        int year = startYear, month = startMonth;

        amortizationSchedule.clear();

        for (RatePhase phase : phases) {
            for (int i = 0; i < phase.getMonths(); i++) {
                double openingBalance = outstanding;
                int days = YearMonth.of(year, month).lengthOfMonth();

                // Interest based on compounding frequency
                double r = getPeriodicRate(phase.getAnnualRate(), days);
                double interest = outstanding * r;

                // Bullet loan → no EMI, only interest accumulation
                outstanding += interest;

                String monthStr = year + "-" + String.format("%02d", month);
                amortizationSchedule.add(new AmortizationEntry(
                    monthStr, openingBalance, interest, 0.0, 0.0, outstanding
                ));

                // Increment month
                month++;
                if (month > 12) {
                    month = 1;
                    year++;
                }
            }
        }

        System.out.printf("Final Bullet Payment = %.2f\n", outstanding);

        // Calculate and store summary totals
        calculateAndStoreSummary();

        // Print the complete amortization schedule
        printAmortizationSchedule();
    }

    private void printAmortizationSchedule() {
        System.out.println("\n=== BULLET LOAN AMORTIZATION SCHEDULE ===");
        System.out.printf("%-10s %-15s %-12s %-15s %-12s %-15s\n",
            "Month", "Opening Bal", "Interest", "Principal", "EMI", "Closing Bal");
        System.out.println("--------------------------------------------------------------------------------");

        for (AmortizationEntry entry : amortizationSchedule) {
            System.out.printf("%-10s %-15.2f %-12.2f %-15.2f %-12.2f %-15.2f\n",
                entry.getMonth(), entry.getOpeningBalance(), entry.getInterest(),
                entry.getPrincipalPayment(), entry.getEmiPayment(), entry.getClosingBalance());
        }

        // Add final bullet payment row (principal + interest at maturity)
        if (!amortizationSchedule.isEmpty()) {
            AmortizationEntry lastEntry = amortizationSchedule.get(amortizationSchedule.size() - 1);
            System.out.println("--------------------------------------------------------------------------------");
            System.out.printf("%-10s %-15s %-12s %-15.2f %-12s %-15.2f\n",
                "BULLET", "N/A", "0.00", principal, "0.00", 0.00);
            System.out.printf("Final Bullet Payment: %.2f\n", lastEntry.getClosingBalance());
        }

        System.out.println("================================================================================");
        System.out.printf("Total Interest Accrued: %.2f\n", loanSummary.getTotalInterestPaid());
        System.out.printf("Principal Amount: %.2f\n", principal);
        System.out.printf("Total Bullet Payment: %.2f\n", loanSummary.getTotalAmountPaid());
        System.out.println("================================================================================");
    }

    // Getters for testing
    public List<AmortizationEntry> getAmortizationSchedule() {
        return new ArrayList<>(amortizationSchedule);
    }

    public double getFinalBulletPayment() {
        if (amortizationSchedule.isEmpty()) {
            return principal;
        }
        return amortizationSchedule.get(amortizationSchedule.size() - 1).getClosingBalance();
    }

    // Method to calculate and store summary totals
    private void calculateAndStoreSummary() {
        double totalInterest = 0;

        for (AmortizationEntry entry : amortizationSchedule) {
            totalInterest += entry.getInterest();
        }

        double totalAmountPaid = totalInterest + principal;

        loanSummary.setTotalInterestPaid(totalInterest);
        loanSummary.setTotalPrincipalPaid(principal);
        loanSummary.setBalloonPayment(0.0); // No separate balloon payment for bullet loans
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

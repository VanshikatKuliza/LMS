package com.lms.simulator;

import java.time.YearMonth;
import java.util.*;
import com.lms.model.CompoundingFrequency;

// ------------------- Calendar Tracker -------------------
class LoanCalendar {
    int year, month;

    LoanCalendar(int year, int month) {
        this.year = year;
        this.month = month;
    }

    void advanceOneMonth() {
        month++;
        if (month > 12) {
            month = 1;
            year++;
        }
    }

    String format() {
        return String.format("%04d-%02d", year, month);
    }
}

// ------------------- Enums -------------------
// CompoundingFrequency is now imported from com.lms.model package

// ------------------- Base Classes -------------------
abstract class Loan {
    protected double principal;
    protected int totalMonths;
    protected int startYear, startMonth;
    protected List<RatePhase> phases;
    protected List<Disbursal> disbursals;
    protected CompoundingFrequency compoundingFrequency;
    protected LoanCalendar cal;

    public Loan(double principal, int totalMonths, int startYear, int startMonth, CompoundingFrequency compoundingFrequency) {
        this.principal = principal;
        this.totalMonths = totalMonths;
        this.startYear = startYear;
        this.startMonth = startMonth;
        this.phases = new ArrayList<>();
        this.disbursals = new ArrayList<>();
        this.compoundingFrequency = compoundingFrequency;
        this.cal = new LoanCalendar(startYear, startMonth);
    }

    public void addPhase(RatePhase phase) {
        phases.add(phase);
    }

    public void addDisbursal(Disbursal d) {
        disbursals.add(d);
    }

    // Interest calculation based on compounding frequency
    protected double accrueInterest(double balance, double annualRate, LoanCalendar cal) {
        if (compoundingFrequency == CompoundingFrequency.DAILY) {
            int days = YearMonth.of(cal.year, cal.month).lengthOfMonth();
            return balance * (Math.pow(1 + annualRate / 100.0 / 365.0, days) - 1);
        } else { // MONTHLY
            double monthlyRate = annualRate / 100.0 / 12.0;
            return balance * monthlyRate;
        }
    }

    public abstract void simulate();
}

class AmortizationEntry {
    String month;
    double openingBalance;
    double interest;
    double principalPayment;
    double emiPayment;
    double closingBalance;

    public AmortizationEntry(String month, double openingBalance, double interest,
                             double principalPayment, double emiPayment, double closingBalance) {
        this.month = month;
        this.openingBalance = openingBalance;
        this.interest = interest;
        this.principalPayment = principalPayment;
        this.emiPayment = emiPayment;
        this.closingBalance = closingBalance;
    }
}

class RatePhase {
    int months;
    double annualRate;
    int moratoriumMonths;
    int moratoriumType; // 0 = none, 1 = No EMI, 2 = Partial EMI, 3 = Interest-only
    double partialEMI;

    public RatePhase(int months, double annualRate,
                     int moratoriumMonths, int moratoriumType, double partialEMI) {
        this.months = months;
        this.annualRate = annualRate;
        this.moratoriumMonths = moratoriumMonths;
        this.moratoriumType = moratoriumType;
        this.partialEMI = partialEMI;
    }
}

class Disbursal {
    double amount;
    int year, month;

    public Disbursal(double amount, int year, int month) {
        this.amount = amount;
        this.year = year;
        this.month = month;
    }
}

class LoanSummary {
    // Add fields and methods as needed
}

// ------------------- EMI Loan -------------------
class EMILoan extends Loan {
    private int option; // 1 = Fixed Tenure, 2 = Fixed EMI
    private List<AmortizationEntry> amortizationSchedule;
    private LoanSummary loanSummary;

    public EMILoan(double principal, int totalMonths, int startYear, int startMonth, CompoundingFrequency compoundingFrequency) {
        super(principal, totalMonths, startYear, startMonth, compoundingFrequency);
        this.amortizationSchedule = new ArrayList<>();
        this.loanSummary = new LoanSummary();
        this.option = 1; // Default to Fixed Tenure
    }
    
    public void setOption(int option) {
        this.option = option;
    }

    @Override
    public void simulate() {
        // Validate phases exist
        if (phases.isEmpty()) {
            System.out.println("Error: No rate phases defined");
            return;
        }
        
        System.out.printf("Debug: Starting EMI simulation with %d phases, option=%d\n", phases.size(), option);
        
        double outstanding = 0; // Start with zero, disbursals add later
        int monthsPassed = 0;
        double fixedEMI = -1;

        amortizationSchedule.clear();

        // If no disbursals, assume full principal is available from start
        if (disbursals.isEmpty()) {
            outstanding = principal;
        } else {
            // Sort disbursals by date
            disbursals.sort(Comparator.comparingInt((Disbursal d) -> d.year * 12 + d.month));

            // Handle disbursal + Pre-EMI phase
            for (Disbursal d : disbursals) {
            // Validate disbursal date is not before loan start
            if (d.year * 12 + d.month < cal.year * 12 + cal.month) {
                System.out.printf("Warning: Disbursal date %d-%02d is before loan start date %s\n", 
                    d.year, d.month, cal.format());
                continue;
            }
            
            // Pre-EMI months until disbursal
            while (!(cal.year == d.year && cal.month == d.month)) {
                double openingBalance = outstanding;
                double interest = accrueInterest(outstanding, phases.get(0).annualRate, cal);
                outstanding += interest;
                outstanding -= interest; // Pre-EMI payment

                amortizationSchedule.add(new AmortizationEntry(
                        cal.format() + " (Pre-EMI)", openingBalance, interest, 0.0, interest, outstanding
                ));

                cal.advanceOneMonth();
                monthsPassed++;
            }
            
            // Process disbursal in current month (don't skip it)
            outstanding += d.amount;
            
            // Add disbursal entry to schedule
            amortizationSchedule.add(new AmortizationEntry(
                    cal.format() + " (Disbursal)", outstanding - d.amount, 0.0, 0.0, 0.0, outstanding
            ));
            
            cal.advanceOneMonth();
            monthsPassed++;
            }
        }

        // Now simulate repayment phases
        for (int i = 0; i < phases.size(); i++) {
            RatePhase phase = phases.get(i);
            System.out.println("\n--- Phase " + (i + 1) + " ---");
            System.out.printf("Debug: Phase months=%d, moratorium=%d, outstanding=%.2f\n", phase.months, phase.moratoriumMonths, outstanding);

            // Apply moratorium if specified
            if (phase.moratoriumMonths > 0) {
                outstanding = applyMoratorium(outstanding, phase);
                monthsPassed += phase.moratoriumMonths;
            }

            // Calculate remaining months for EMI phase
            int phaseEMIMonths = phase.months - phase.moratoriumMonths;
            System.out.printf("Debug: phaseEMIMonths=%d\n", phaseEMIMonths);
            if (phaseEMIMonths <= 0) continue;

            if (option == 1) { // Fixed Tenure
                int remainingMonths = totalMonths - monthsPassed;
                double emi = findEMI(outstanding, phase.annualRate, remainingMonths);
                System.out.printf("Calculated EMI for Phase %d = %.2f\n", i + 1, emi);
                System.out.printf("Debug: remainingMonths=%d, monthsPassed=%d, totalMonths=%d\n", remainingMonths, monthsPassed, totalMonths);
                outstanding = simulatePhase(outstanding, emi, phase.annualRate, remainingMonths);
            } else { // Fixed EMI
                if (fixedEMI < 0) {
                    int remainingMonths = totalMonths - monthsPassed;
                    fixedEMI = findEMI(outstanding, phase.annualRate, remainingMonths);
                    System.out.printf("Initial Fixed EMI = %.2f\n", fixedEMI);
                }
                int remainingMonths = totalMonths - monthsPassed;
                outstanding = simulatePhase(outstanding, fixedEMI, phase.annualRate, remainingMonths);

                if (i == phases.size() - 1) {
                    int newTenure = findTenure(outstanding, fixedEMI, phase.annualRate);
                    System.out.printf("New Tenure required = %d months (instead of %d)\n",
                            monthsPassed + newTenure, totalMonths);
                }
            }
            monthsPassed += phaseEMIMonths;
            System.out.printf("Outstanding after Phase %d = %.2f\n", i + 1, outstanding);
        }

        printAmortizationSchedule();
    }

    private double applyMoratorium(double balance, RatePhase phase) {
        for (int m = 0; m < phase.moratoriumMonths; m++) {
            double openingBalance = balance;
            double interest = accrueInterest(balance, phase.annualRate, cal);
            balance += interest;
            
            double payment = 0.0;
            double principalPayment = 0.0;
            
            if (phase.moratoriumType == 1) {
                // No EMI - only interest compounds
                payment = 0.0;
            } else if (phase.moratoriumType == 2) {
                // Partial EMI - cap payment to interest (don't reduce principal)
                payment = Math.min(phase.partialEMI, interest);
                balance -= payment;
            } else if (phase.moratoriumType == 3) {
                // Interest-only - pay exactly the interest
                payment = interest;
                balance -= payment;
            }
            
            amortizationSchedule.add(new AmortizationEntry(
                    cal.format() + " (Moratorium)", openingBalance, interest, principalPayment, payment, balance
            ));
            cal.advanceOneMonth();
        }
        return balance;
    }

    private double simulatePhase(double balance, double emi, double annualRate, int months) {
        for (int i = 0; i < months; i++) {
            double openingBalance = balance;
            double interest = accrueInterest(balance, annualRate, cal);
            balance += interest;
            
            double actualPayment = Math.min(emi, balance); // Handle final payment
            double principalPayment = Math.max(0, actualPayment - interest);
            balance -= actualPayment;
            
            // Use tolerance-based check for floating point precision
            if (Math.abs(balance) < 1e-6) balance = 0;

            amortizationSchedule.add(new AmortizationEntry(
                    cal.format(), openingBalance, interest, principalPayment, actualPayment, balance
            ));
            cal.advanceOneMonth();
            
            if (balance <= 0) break; // Loan fully paid
        }
        return balance;
    }

    private double findEMI(double balance, double annualRate, int monthsRemaining) {
        if (monthsRemaining <= 0) return 0.0;
        
        double lo = 0;
        double hi = balance * (1 + annualRate / 100.0); // Dynamic upper bound
        
        // Ensure upper bound is sufficient
        while (simulatePhaseTest(balance, hi, annualRate, monthsRemaining) > 0) {
            hi *= 2;
        }
        
        double tol = 0.01;
        while (hi - lo > tol) {
            double mid = (lo + hi) / 2.0;
            double finalBalance = simulatePhaseTest(balance, mid, annualRate, monthsRemaining);
            if (finalBalance > 0) lo = mid;
            else hi = mid;
        }
        return (lo + hi) / 2.0;
    }

    private double simulatePhaseTest(double balance, double emi, double annualRate, int months) {
        LoanCalendar tempCal = new LoanCalendar(cal.year, cal.month);
        for (int i = 0; i < months; i++) {
            double interest = accrueInterest(balance, annualRate, tempCal);
            balance += interest;
            balance -= emi;
            tempCal.advanceOneMonth();
        }
        return balance;
    }

    private int findTenure(double balance, double emi, double annualRate) {
        LoanCalendar tempCal = new LoanCalendar(cal.year, cal.month);
        int months = 0;
        while (balance > 0 && months < 1000) {
            double interest = accrueInterest(balance, annualRate, tempCal);
            balance += interest;
            balance -= emi;
            months++;
            tempCal.advanceOneMonth();
        }
        return months;
    }

    private void printAmortizationSchedule() {
        System.out.println("\n=== EMI LOAN AMORTIZATION SCHEDULE ===");
        System.out.printf("%-15s %-15s %-12s %-15s %-12s %-15s\n",
                "Month", "Opening Bal", "Interest", "Principal", "EMI", "Closing Bal");
        System.out.println("--------------------------------------------------------------------------------");

        double totalInterest = 0, totalPrincipal = 0, totalEMI = 0;

        for (AmortizationEntry entry : amortizationSchedule) {
            System.out.printf("%-15s %-15.2f %-12.2f %-15.2f %-12.2f %-15.2f\n",
                    entry.month, entry.openingBalance, entry.interest,
                    entry.principalPayment, entry.emiPayment, entry.closingBalance);

            totalInterest += entry.interest;
            totalPrincipal += entry.principalPayment;
            totalEMI += entry.emiPayment;
        }

        System.out.println("================================================================================");
        System.out.printf("Total Interest Paid: %.2f\n", totalInterest);
        System.out.printf("Total Principal Paid: %.2f\n", totalPrincipal);
        System.out.printf("Total EMI Paid: %.2f\n", totalEMI);
        System.out.printf("Original Principal: %.2f\n", principal);
        System.out.println("================================================================================");
    }
}

// ------------------- Bullet Loan -------------------
class BulletLoan extends Loan {
    public BulletLoan(double principal, int totalMonths, int startYear, int startMonth, CompoundingFrequency compoundingFrequency) {
        super(principal, totalMonths, startYear, startMonth, compoundingFrequency);
    }

    @Override
    public void simulate() {
        if (phases.isEmpty()) {
            System.out.println("Error: No rate phases defined");
            return;
        }
        
        double outstanding = 0; // Start with zero, add disbursals
        double totalInterest = 0;
        
        // Sort disbursals by date
        disbursals.sort(Comparator.comparingInt((Disbursal d) -> d.year * 12 + d.month));
        
        // Handle disbursals first
        for (Disbursal d : disbursals) {
            // Validate disbursal date
            if (d.year * 12 + d.month < cal.year * 12 + cal.month) {
                System.out.printf("Warning: Disbursal date %d-%02d is before loan start date %s\n", 
                    d.year, d.month, cal.format());
                continue;
            }
            
            // Accrue interest until disbursal
            while (!(cal.year == d.year && cal.month == d.month)) {
                if (outstanding > 0) {
                    double interest = accrueInterest(outstanding, phases.get(0).annualRate, cal);
                    outstanding += interest;
                    totalInterest += interest;
                    System.out.printf("%s | Interest: %.2f | Outstanding: %.2f\n",
                            cal.format(), interest, outstanding);
                }
                cal.advanceOneMonth();
            }
            
            // Add disbursal
            outstanding += d.amount;
            System.out.printf("%s | Disbursal: %.2f | Outstanding: %.2f\n",
                    cal.format(), d.amount, outstanding);
            cal.advanceOneMonth();
        }
        
        // If no disbursals, start with full principal
        if (disbursals.isEmpty()) {
            outstanding = principal;
        }

        // Continue accruing interest for remaining phases
        for (RatePhase phase : phases) {
            for (int i = 0; i < phase.months; i++) {
                double interest = accrueInterest(outstanding, phase.annualRate, cal);
                outstanding += interest;
                totalInterest += interest;
                System.out.printf("%s | Interest: %.2f | Outstanding: %.2f\n",
                        cal.format(), interest, outstanding);
                cal.advanceOneMonth();
            }
        }

        System.out.printf("Total Interest Accrued: %.2f\n", totalInterest);
        System.out.printf("Final Bullet Payment: %.2f\n", outstanding);
    }
}

// ------------------- Balloon Loan -------------------
class BalloonLoan extends Loan {
    private double balloonPct;

    public BalloonLoan(double principal, int totalMonths, int startYear, int startMonth, double balloonPct, CompoundingFrequency compoundingFrequency) {
        super(principal, totalMonths, startYear, startMonth, compoundingFrequency);
        this.balloonPct = balloonPct;
    }

    @Override
    public void simulate() {
        if (phases.isEmpty()) {
            System.out.println("Error: No rate phases defined");
            return;
        }
        
        double balloonAmount = principal * balloonPct / 100.0;
        double amortizedPrincipal = principal - balloonAmount;
        double outstanding = 0; // Start with zero, add disbursals
        double totalInterest = 0;
        int monthsPassed = 0;
        
        // Sort disbursals by date
        disbursals.sort(Comparator.comparingInt((Disbursal d) -> d.year * 12 + d.month));
        
        // Handle disbursals first (similar to EMI loan)
        for (Disbursal d : disbursals) {
            if (d.year * 12 + d.month < cal.year * 12 + cal.month) {
                System.out.printf("Warning: Disbursal date %d-%02d is before loan start date %s\n", 
                    d.year, d.month, cal.format());
                continue;
            }
            
            while (!(cal.year == d.year && cal.month == d.month)) {
                if (outstanding > 0) {
                    double interest = accrueInterest(outstanding, phases.get(0).annualRate, cal);
                    outstanding += interest;
                    totalInterest += interest;
                    System.out.printf("%s | Interest: %.2f | Outstanding: %.2f\n",
                            cal.format(), interest, outstanding);
                }
                cal.advanceOneMonth();
                monthsPassed++;
            }
            
            outstanding += d.amount;
            System.out.printf("%s | Disbursal: %.2f | Outstanding: %.2f\n",
                    cal.format(), d.amount, outstanding);
            cal.advanceOneMonth();
            monthsPassed++;
        }
        
        // If no disbursals, start with full principal
        if (disbursals.isEmpty()) {
            outstanding = amortizedPrincipal;
        }
        
        // Now simulate phase by phase with proper EMI calculation for each phase
        for (int phaseIdx = 0; phaseIdx < phases.size(); phaseIdx++) {
            RatePhase phase = phases.get(phaseIdx);
            
            // Calculate EMI for this phase based on remaining balance and months
            int remainingMonths = totalMonths - monthsPassed;
            if (remainingMonths <= 0) break;
            
            double monthlyRate = phase.annualRate / 100.0 / 12.0;
            double emi = 0;
            if (monthlyRate > 0) {
                emi = outstanding * monthlyRate * Math.pow(1 + monthlyRate, remainingMonths) / 
                      (Math.pow(1 + monthlyRate, remainingMonths) - 1);
            } else {
                emi = outstanding / remainingMonths;
            }
            
            for (int i = 0; i < phase.months && outstanding > 0 && monthsPassed < totalMonths; i++) {
                double openingBalance = outstanding;
                double interest = accrueInterest(outstanding, phase.annualRate, cal);
                outstanding += interest;
                
                double actualPayment = Math.min(emi, outstanding);
                double principalPayment = Math.max(0, actualPayment - interest);
                outstanding -= actualPayment;
                totalInterest += interest;
                
                // Use tolerance-based check
                if (Math.abs(outstanding) < 1e-6) outstanding = 0;
                
                System.out.printf("%s | Payment: %.2f | Interest: %.2f | Principal: %.2f | Outstanding: %.2f\n",
                        cal.format(), actualPayment, interest, principalPayment, outstanding);
                cal.advanceOneMonth();
                monthsPassed++;
            }
        }

        System.out.printf("Total Interest Paid: %.2f\n", totalInterest);
        System.out.printf("Remaining Amortized Balance: %.2f\n", outstanding);
        System.out.printf("Balloon Payment at end: %.2f\n", balloonAmount);
        System.out.printf("Total Final Payment: %.2f\n", outstanding + balloonAmount);
    }
}

// ------------------- Main Simulator -------------------
public class LoanSimulator {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Choose Loan Type: 1 = EMI Loan, 2 = Bullet Loan, 3 = Balloon Loan");
        int type = sc.nextInt();

        System.out.print("Enter principal amount: ");
        double principal = sc.nextDouble();

        System.out.print("Enter total tenure in months: ");
        int totalMonths = sc.nextInt();

        System.out.print("Enter loan start year: ");
        int startYear = sc.nextInt();

        System.out.print("Enter loan start month (1-12): ");
        int startMonth = sc.nextInt();

        System.out.print("Choose compounding frequency (1 = Daily, 2 = Monthly): ");
        int freqChoice = sc.nextInt();
        CompoundingFrequency frequency = (freqChoice == 2) ? CompoundingFrequency.MONTHLY : CompoundingFrequency.DAILY;

        Loan loan = null;
        if (type == 1) {
            System.out.print("Choose option: 1 = Fixed Tenure, 2 = Fixed EMI: ");
            int option = sc.nextInt();
            loan = new EMILoan(principal, totalMonths, startYear, startMonth, frequency);
            ((EMILoan) loan).setOption(option);
        } else if (type == 2) {
            loan = new BulletLoan(principal, totalMonths, startYear, startMonth, frequency);
        } else if (type == 3) {
            System.out.print("Enter balloon percentage: ");
            double balloonPct = sc.nextDouble();
            loan = new BalloonLoan(principal, totalMonths, startYear, startMonth, balloonPct, frequency);
        } else {
            System.out.println("Invalid loan type. Exiting.");
            sc.close();
            return;
        }

        System.out.print("Enter number of disbursals: ");
        int dCount = sc.nextInt();
        for (int i = 1; i <= dCount; i++) {
            System.out.println("\n--- Disbursal " + i + " ---");
            System.out.print("Enter disbursal amount: ");
            double amt = sc.nextDouble();
            System.out.print("Enter year: ");
            int dy = sc.nextInt();
            System.out.print("Enter month (1-12): ");
            int dm = sc.nextInt();
            loan.addDisbursal(new Disbursal(amt, dy, dm));
        }

        System.out.print("Enter number of rate phases: ");
        int phases = sc.nextInt();

        for (int i = 1; i <= phases; i++) {
            System.out.println("\n--- Rate Phase " + i + " ---");
            System.out.print("Enter months for this phase: ");
            int phaseMonths = sc.nextInt();

            System.out.print("Enter annual interest rate (%): ");
            double annualRate = sc.nextDouble();

            int moratoriumMonths = 0, moratoriumType = 0;
            double partialEMI = 0;
            if (type == 1) { // Only EMI loan supports moratorium
                System.out.print("Enter moratorium months in this phase (0 if none): ");
                moratoriumMonths = sc.nextInt();
                if (moratoriumMonths > 0) {
                    System.out.print("Choose moratorium type (1 = No EMI, 2 = Partial EMI, 3 = Interest-only): ");
                    moratoriumType = sc.nextInt();
                    if (moratoriumType == 2) {
                        System.out.print("Enter partial EMI amount: ");
                        partialEMI = sc.nextDouble();
                    }
                }
            }
            loan.addPhase(new RatePhase(phaseMonths, annualRate, moratoriumMonths, moratoriumType, partialEMI));
        }

        loan.simulate();
        sc.close();
    }
}

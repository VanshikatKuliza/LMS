export interface DisbursalSchedule {
  id: string;
  amount: number;
  disbursalDay: number;
  disbursalMonth: number;
  disbursalYear: number;
  description?: string;
}

export interface RatePhase {
  months: number;
  annualRate: number;
  moratoriumMonths?: number;
  moratoriumType?: number;
  partialEMI?: number;
}

export interface LoanRequest {
  principal: number;
  tenure: number;
  startYear: number;
  startMonth: number;
  startDay: number;
  compoundingFrequency: 'DAILY' | 'MONTHLY';
  option: 1 | 2; // 1 = Fixed Tenure, 2 = Fixed EMI
  ratePhases: RatePhase[];
  disbursalSchedule?: DisbursalSchedule[];
}

export interface LoanSummary {
  totalPrincipal: number;
  totalInterest: number;
  totalAmountPaid: number;
  preEmiInterestPaid: number;
  regularEmiInterestPaid: number;
  balloonPayment: number;
}

export interface LoanCalculationResponse {
  loanId: string;
  status: 'SUCCESS' | 'ERROR';
  message: string;
  summary: LoanSummary;
}

export interface AmortizationEntry {
  month: string;
  paymentDate?: string;
  description?: string;
  // Backend field names
  openingBalance: number;
  interest: number;
  principalPayment: number;
  emiPayment: number;
  closingBalance: number;
  // Legacy field names for compatibility
  interestPayment?: number;
  remainingPrincipal?: number;
}

export interface Charge {
  id: string;
  name: string;
  type: 'UPFRONT' | 'WITH_EMI';
  amount: number;
  status: 'PAID' | 'NOT_PAID';
}

export interface LoanFormData {
  principal: number;
  tenure: number;
  startYear: number;
  startMonth: number;
  startDay: number;
  loanType: 1 | 2;
  option: 1 | 2; // Same as loanType for API compatibility
  benchmark: number;
  spread: number;
  compoundingFrequency: 'DAILY' | 'MONTHLY';
  // Pre-EMI fields
  moratoriumMonths?: number;
  moratoriumType?: number | -1; // -1 = No Moratorium, 0 = Interest Only, 1 = EMI Deferment, 2 = Partial EMI
  partialEMI?: number;
  // Rate phases
  ratePhases: RatePhase[];
  // Disbursal schedule
  disbursalSchedule: DisbursalSchedule[];
}

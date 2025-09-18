import axios from 'axios';
import { LoanRequest, LoanCalculationResponse, AmortizationEntry, LoanSummary } from '../types/loan';

const API_BASE_URL = 'http://localhost:8081/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const loanAPI = {
  // Calculate loan
  calculateLoan: async (loanData: LoanRequest): Promise<LoanCalculationResponse> => {
    console.log('=== API CALCULATE LOAN ===');
    console.log('Sending loan request:', JSON.stringify(loanData, null, 2));
    const response = await api.post<LoanCalculationResponse>('/loan/calculate', loanData);
    console.log('Calculate response:', response.data);
    console.log('==========================');
    return response.data;
  },

  // Get amortization schedule
  getAmortizationSchedule: async (loanId: string): Promise<AmortizationEntry[]> => {
    console.log('=== API SCHEDULE FETCH ===');
    console.log('Requesting schedule for loan ID:', loanId);
    const response = await api.get<AmortizationEntry[]>(`/v2/loan/${loanId}/schedule`);
    console.log('API Response received:', response.data.length, 'entries');
    if (response.data.length > 0) {
      console.log('First entry EMI:', response.data[0].emiPayment);
      console.log('Sample EMI values:', response.data.slice(0, 5).map(e => e.emiPayment));
    }
    console.log('=========================');
    return response.data;
  },

  // Get loan summary
  getLoanSummary: async (loanId: string): Promise<LoanSummary> => {
    const response = await api.get<LoanSummary>(`/loan/${loanId}/summary`);
    return response.data;
  },

  // Health check
  healthCheck: async (): Promise<string> => {
    const response = await api.get<string>('/loan/health');
    return response.data;
  },
};

export default api;

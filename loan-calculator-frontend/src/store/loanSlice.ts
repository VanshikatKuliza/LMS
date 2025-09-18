import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit';
import { loanAPI } from '../services/api';
import { LoanFormData, LoanCalculationResponse, AmortizationEntry, Charge } from '../types/loan';

interface LoanState {
  formData: LoanFormData;
  currentLoan: LoanCalculationResponse | null;
  amortizationSchedule: AmortizationEntry[];
  charges: Charge[];
  loading: boolean;
  error: string | null;
  customerId: string;
}

const initialState: LoanState = {
  formData: {
    principal: 500000,
    tenure: 120,
    startYear: 2024,
    startMonth: 1,
    startDay: 1,
    loanType: 1,
    option: 1,
    benchmark: 6.5,
    spread: 2.5,
    compoundingFrequency: 'MONTHLY',
    // Pre-EMI defaults
    moratoriumMonths: 0,
    moratoriumType: -1, // -1 = No Moratorium
    partialEMI: 0,
    // Rate phases
    ratePhases: [
      {
        months: 120,
        annualRate: 9.0,
        moratoriumMonths: 0,
        moratoriumType: 0,
        partialEMI: 0
      }
    ],
    // Disbursal schedule
    disbursalSchedule: [
      {
        id: '1',
        amount: 500000,
        disbursalDay: 1,
        disbursalMonth: 1,
        disbursalYear: 2024,
        description: 'Initial disbursal'
      }
    ],
  },
  currentLoan: null,
  amortizationSchedule: [],
  charges: [],
  loading: false,
  error: null,
  customerId: '',
};

// Async thunks
export const calculateLoan = createAsyncThunk(
  'loan/calculate',
  async (params: { formData: LoanFormData; customerId?: string }) => {
    const { formData, customerId } = params;
    const effectiveRate = formData.benchmark + formData.spread;
    
    // Handle moratorium settings - if "No Moratorium" is selected, set months to 0
    const actualMoratoriumMonths = formData.moratoriumType === -1 ? 0 : (formData.moratoriumMonths || 0);
    const actualMoratoriumType = formData.moratoriumType === -1 ? 0 : (formData.moratoriumType || 0);
    
    console.log('=== MORATORIUM DEBUG ===');
    console.log('Form moratoriumType:', formData.moratoriumType);
    console.log('Form moratoriumMonths:', formData.moratoriumMonths);
    console.log('Actual moratoriumType:', actualMoratoriumType);
    console.log('Actual moratoriumMonths:', actualMoratoriumMonths);
    console.log('========================');
    
    const loanRequest = {
      principal: formData.principal,
      tenure: formData.tenure,
      startYear: formData.startYear,
      startMonth: formData.startMonth,
      startDay: formData.startDay,
      compoundingFrequency: formData.compoundingFrequency,
      option: formData.loanType,
      customerId: customerId,
      ratePhases: formData.ratePhases.length > 0 ? 
        formData.ratePhases.map(phase => ({
          ...phase,
          moratoriumMonths: actualMoratoriumMonths,
          moratoriumType: actualMoratoriumType,
          partialEMI: formData.partialEMI || 0.0,
        })) : [
        {
          months: formData.tenure,
          annualRate: effectiveRate,
          moratoriumMonths: actualMoratoriumMonths,
          moratoriumType: actualMoratoriumType,
          partialEMI: formData.partialEMI || 0.0,
        },
      ],
      disbursalSchedule: formData.disbursalSchedule,
    };

    return await loanAPI.calculateLoan(loanRequest);
  }
);

export const fetchAmortizationSchedule = createAsyncThunk(
  'loan/fetchAmortizationSchedule',
  async (loanId: string) => {
    console.log('=== REDUX SCHEDULE FETCH ===');
    console.log('Fetching schedule for loan ID:', loanId);
    const response = await loanAPI.getAmortizationSchedule(loanId);
    console.log('Schedule response received:', response.length, 'entries');
    if (response.length > 0) {
      console.log('First entry EMI:', response[0].emiPayment);
      console.log('Sample entries EMI values:', response.slice(0, 5).map((e: any) => e.emiPayment));
    }
    console.log('========================');
    return response;
  }
);

const loanSlice = createSlice({
  name: 'loan',
  initialState,
  reducers: {
    updateFormData: (state, action: PayloadAction<Partial<LoanFormData>>) => {
      state.formData = { ...state.formData, ...action.payload };
    },
    updateBenchmark: (state, action: PayloadAction<number>) => {
      state.formData.benchmark = action.payload;
    },
    addCharge: (state, action: PayloadAction<Charge>) => {
      state.charges.push(action.payload);
    },
    removeCharge: (state, action: PayloadAction<string>) => {
      state.charges = state.charges.filter(charge => charge.id !== action.payload);
    },
    updateChargeStatus: (state, action: PayloadAction<{ id: string; status: 'PAID' | 'NOT_PAID' }>) => {
      const charge = state.charges.find(c => c.id === action.payload.id);
      if (charge) {
        charge.status = action.payload.status;
      }
    },
    clearError: (state) => {
      state.error = null;
    },
    setCustomerId: (state, action: PayloadAction<string>) => {
      state.customerId = action.payload;
    },
  },
  extraReducers: (builder) => {
    builder
      // Calculate loan
      .addCase(calculateLoan.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(calculateLoan.fulfilled, (state, action) => {
        state.loading = false;
        state.currentLoan = action.payload;
      })
      .addCase(calculateLoan.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || 'Failed to calculate loan';
      })
      // Fetch schedule
      .addCase(fetchAmortizationSchedule.pending, (state) => {
        state.loading = true;
      })
      .addCase(fetchAmortizationSchedule.fulfilled, (state, action) => {
        state.loading = false;
        state.amortizationSchedule = action.payload;
      })
      .addCase(fetchAmortizationSchedule.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || 'Failed to fetch schedule';
      });
  },
});

export const {
  updateFormData,
  updateBenchmark,
  addCharge,
  removeCharge,
  updateChargeStatus,
  clearError,
  setCustomerId,
} = loanSlice.actions;

export default loanSlice.reducer;

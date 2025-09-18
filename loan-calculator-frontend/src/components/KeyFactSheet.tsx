import React from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  Typography,
  Box,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
} from '@mui/material';
import { LoanSummary, LoanFormData, AmortizationEntry } from '../types/loan';

interface KeyFactSheetProps {
  open: boolean;
  onClose: () => void;
  loanSummary: LoanSummary | null;
  loanData: LoanFormData;
  amortizationSchedule?: AmortizationEntry[];
  onPrint?: () => void;
}

const KeyFactSheet: React.FC<KeyFactSheetProps> = ({
  open,
  onClose,
  loanSummary,
  loanData,
  amortizationSchedule,
  onPrint,
}) => {
  if (!loanSummary) return null;

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 2,
    }).format(amount);
  };

  const formatPercentage = (rate: number) => {
    return `${rate.toFixed(2)}%`;
  };

  const formatDate = (day: number, month: number, year: number) => {
    return `${day.toString().padStart(2, '0')}/${month.toString().padStart(2, '0')}/${year}`;
  };

  const calculateAPR = () => {
    const totalAmount = loanSummary.totalAmountPaid;
    const principal = loanSummary.totalPrincipal;
    const tenureInYears = loanData.tenure / 12;
    
    // Simple APR calculation: ((Total Amount / Principal) ^ (1/years)) - 1
    const apr = (Math.pow(totalAmount / principal, 1 / tenureInYears) - 1) * 100;
    return apr;
  };

  return (
    <Dialog open={open} onClose={onClose} maxWidth="lg" fullWidth>
      <DialogTitle>
        <Typography variant="h5" component="div" sx={{ fontWeight: 'bold', textAlign: 'center' }}>
          Part 1 (Interest rate and fees/charges)
        </Typography>
      </DialogTitle>
      
      <DialogContent>
        <Box sx={{ p: 1 }}>
          <TableContainer component={Paper}>
            <Table size="small" sx={{ border: '1px solid #ccc' }}>
              <TableBody>
                {/* Row 1: Date and Working Day */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold', width: '5%' }}>1</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold', width: '40%' }}>Date</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', width: '40%' }}>{formatDate(loanData.startDay, loanData.startMonth, loanData.startYear)}</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', width: '15%' }}>Working Day</TableCell>
                </TableRow>
                
                {/* Row 1a: Loan proposal / account No. */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>1a</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Loan proposal / account No.</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }}>Type of Loan</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }}>EMI</TableCell>
                </TableRow>
                
                {/* Row 1a: Name of the Borrower */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>1a</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Name of the Borrower</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }} colSpan={2}></TableCell>
                </TableRow>
                
                {/* Row 2: Sanctioned Loan amount */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>2</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Sanctioned Loan amount (in Rupees)</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }} colSpan={2}>{formatCurrency(loanSummary.totalPrincipal)}</TableCell>
                </TableRow>
                
                {/* Row 3: Disbursal schedule */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>3</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Disbursal schedule</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }}>
                    {loanData.disbursalSchedule && loanData.disbursalSchedule.length > 1 ? 'Staggered' : '100% Upfront'}
                  </TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }}></TableCell>
                </TableRow>
                
                {/* Row 4: Loan term */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>4</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Loan term (months)</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }} colSpan={2}>{loanData.tenure}</TableCell>
                </TableRow>
                
                {/* Row 5: Instalment details */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>5</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Instalment details</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }} colSpan={2}>NA</TableCell>
                </TableRow>
                
                {/* Row 6: Interest rate */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>6</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Interest rate (%) and type (fixed or floating or hybrid)</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }}>{formatPercentage(loanData.ratePhases[0]?.annualRate || 0)}</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }}>Floating</TableCell>
                </TableRow>
                
                {/* Row 7: Additional Information */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>7</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Additional Information in case of Floating rate of interest</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }} colSpan={2}>NA</TableCell>
                </TableRow>
                
                {/* Row 8: Fee/Charges */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>8</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Fee/Charges</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }} colSpan={2}>NA</TableCell>
                </TableRow>
                
                {/* Row 9: APR */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>9</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Annual Percentage Rate (APR) (%)</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }} colSpan={2}>{formatPercentage(calculateAPR())}</TableCell>
                </TableRow>
                
                {/* Row 10: Details of Contingent Charges */}
                <TableRow>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>10</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Details of Contingent Charges (in ₹ or %, as applicable)</TableCell>
                  <TableCell sx={{ border: '1px solid #ccc' }} colSpan={2}>
                    (i) Penal charges: 18% per annum on overdue installments<br/>
                    (ii) Other penal charges: NA<br/>
                    (iii) Foreclosure charges: 2.5% on prepayment exceeding 25% of outstanding principal
                  </TableCell>
                </TableRow>
              </TableBody>
            </Table>
          </TableContainer>
          
          {/* Amortization Schedule */}
          {amortizationSchedule && amortizationSchedule.length > 0 && (
            <Box sx={{ mt: 4 }}>
              <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold', textAlign: 'center' }}>
                AMORTIZATION SCHEDULE
              </Typography>
              <TableContainer component={Paper}>
                <Table size="small" sx={{ border: '1px solid #ccc' }}>
                  <TableHead>
                    <TableRow>
                      <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Month</TableCell>
                      <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Opening Balance</TableCell>
                      <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>EMI Payment</TableCell>
                      <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Principal</TableCell>
                      <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Interest</TableCell>
                      <TableCell sx={{ border: '1px solid #ccc', fontWeight: 'bold' }}>Closing Balance</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {amortizationSchedule.map((entry, index) => (
                      <TableRow key={index}>
                        <TableCell sx={{ border: '1px solid #ccc' }}>{entry.description || `EMI-${index + 1}`}</TableCell>
                        <TableCell sx={{ border: '1px solid #ccc' }}>{formatCurrency(entry.openingBalance || 0)}</TableCell>
                        <TableCell sx={{ border: '1px solid #ccc' }}>{formatCurrency(entry.emiPayment || 0)}</TableCell>
                        <TableCell sx={{ border: '1px solid #ccc' }}>{formatCurrency(entry.principalPayment || 0)}</TableCell>
                        <TableCell sx={{ border: '1px solid #ccc' }}>{formatCurrency(entry.interest || 0)}</TableCell>
                        <TableCell sx={{ border: '1px solid #ccc' }}>{formatCurrency(entry.closingBalance || 0)}</TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </TableContainer>
            </Box>
          )}
        </Box>
      </DialogContent>

      <DialogActions sx={{ p: 3 }}>
        <Button onClick={onClose} variant="outlined">
          Close
        </Button>
        <Button 
          onClick={() => window.print()} 
          variant="contained" 
          color="primary"
        >
          Print / Save as PDF
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default KeyFactSheet;

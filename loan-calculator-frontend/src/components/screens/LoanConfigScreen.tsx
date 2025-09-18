import React from 'react';
import {
  Box,
  Typography,
  Paper
} from '@mui/material';
import { AccountBalance } from '@mui/icons-material';
import LoanSetupForm from '../LoanSetupForm';

interface LoanConfigScreenProps {
  selectedLoan: any;
  onLoanSelect: (loan: any) => void;
  customerId: string;
}

const LoanConfigScreen: React.FC<LoanConfigScreenProps> = ({
  selectedLoan,
  onLoanSelect,
  customerId
}) => {
  return (
    <Box sx={{ p: 3 }}>
      <Paper elevation={3} sx={{ p: 3 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
          <AccountBalance sx={{ mr: 2, color: 'primary.main' }} />
          <Typography variant="h5" component="h2">
            Loan Configuration & KFS Generation
          </Typography>
        </Box>

        <Typography variant="body1" color="text.secondary" sx={{ mb: 3 }}>
          Configure loan parameters including moratorium periods and disbursal schedule. 
          The system will generate an initial Key Fact Sheet based on your planned schedule.
        </Typography>

        {/* Use the comprehensive loan setup form */}
        <LoanSetupForm customerId={customerId} />
      </Paper>
    </Box>
  );
};

export default LoanConfigScreen;

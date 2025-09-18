import React, { useState } from 'react';
import {
  Box,
  AppBar,
  Toolbar,
  Typography,
  Container,
  Paper,
  Stepper,
  Step,
  StepLabel,
  Button,
  Alert
} from '@mui/material';
import { AccountBalance, ArrowBack, ArrowForward } from '@mui/icons-material';
import CustomerSearchSimple from './CustomerSearchSimple';
import LoanManagement from './LoanManagement';
import LoanCalculator from './LoanCalculator';

interface Customer {
  customerId: string;
  name: string;
  email: string;
  phone: string;
  address?: string;
  isActive: boolean;
}

const steps = ['Loan Calculator', 'Customer Search', 'Loan Management'];

const LMSApp: React.FC = () => {
  const [activeStep, setActiveStep] = useState(0);
  const [selectedCustomer, setSelectedCustomer] = useState<Customer | null>(null);
  const [selectedLoanId, setSelectedLoanId] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const handleCustomerSelect = (customer: Customer) => {
    setSelectedCustomer(customer);
    setError(null);
  };

  const handleLoanSelect = (loanId: string) => {
    setSelectedLoanId(loanId);
    setActiveStep(1);
    setError(null);
  };

  const handleNext = () => {
    if (activeStep === 1 && (!selectedCustomer || !selectedLoanId)) {
      setError('Please select a customer and loan before proceeding');
      return;
    }
    setActiveStep((prevActiveStep) => prevActiveStep + 1);
    setError(null);
  };

  const handleBack = () => {
    setActiveStep((prevActiveStep) => prevActiveStep - 1);
    setError(null);
  };

  const handleReset = () => {
    setActiveStep(0);
    setSelectedCustomer(null);
    setSelectedLoanId(null);
    setError(null);
  };

  const getStepContent = (step: number) => {
    switch (step) {
      case 0:
        return <LoanCalculator />;
      case 1:
        return (
          <CustomerSearchSimple
            onCustomerSelect={handleCustomerSelect}
            onLoanSelect={handleLoanSelect}
          />
        );
      case 2:
        return selectedCustomer && selectedLoanId ? (
          <LoanManagement
            loanId={selectedLoanId}
            customerId={selectedCustomer.customerId}
          />
        ) : (
          <Alert severity="error">
            Customer and loan selection required
          </Alert>
        );
      default:
        return 'Unknown step';
    }
  };

  return (
    <Box sx={{ flexGrow: 1 }}>
      {/* App Bar */}
      <AppBar position="static" sx={{ mb: 3 }}>
        <Toolbar>
          <AccountBalance sx={{ mr: 2 }} />
          <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
            Loan Management System
          </Typography>
          {selectedCustomer && (
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
              <Typography variant="body2">
                Customer: {selectedCustomer.name} ({selectedCustomer.customerId})
              </Typography>
              {selectedLoanId && (
                <Typography variant="body2">
                  Loan: {selectedLoanId}
                </Typography>
              )}
            </Box>
          )}
        </Toolbar>
      </AppBar>

      <Container maxWidth="xl">
        {/* Stepper */}
        <Paper sx={{ p: 3, mb: 3 }}>
          <Stepper activeStep={activeStep}>
            {steps.map((label) => (
              <Step key={label}>
                <StepLabel>{label}</StepLabel>
              </Step>
            ))}
          </Stepper>

          {/* Navigation Buttons */}
          <Box sx={{ display: 'flex', justifyContent: 'space-between', mt: 3 }}>
            <Button
              disabled={activeStep === 0}
              onClick={handleBack}
              startIcon={<ArrowBack />}
            >
              Back
            </Button>
            
            <Box sx={{ display: 'flex', gap: 1 }}>
              <Button onClick={handleReset}>
                Reset
              </Button>
              {activeStep < steps.length - 1 && (
                <Button
                  variant="contained"
                  onClick={handleNext}
                  endIcon={<ArrowForward />}
                  disabled={activeStep === 1 && (!selectedCustomer || !selectedLoanId)}
                >
                  Next
                </Button>
              )}
            </Box>
          </Box>
        </Paper>

        {/* Error Alert */}
        {error && (
          <Alert severity="error" sx={{ mb: 3 }}>
            {error}
          </Alert>
        )}

        {/* Step Content */}
        <Paper sx={{ minHeight: '60vh' }}>
          {getStepContent(activeStep)}
        </Paper>
      </Container>
    </Box>
  );
};

export default LMSApp;

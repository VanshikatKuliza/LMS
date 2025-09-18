import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  TextField,
  Button,
  Grid,
  Alert,
  CircularProgress,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Divider
} from '@mui/material';
import { PersonAdd, AccountBalance } from '@mui/icons-material';

interface CustomerCreationFormProps {
  onCustomerCreated: (customer: any) => void;
  onClose: () => void;
  open: boolean;
}

interface LoanForm {
  loanType: string;
  sanctionAmount: string;
  sanctionedDate: string;
  maturityDate: string;
  initialRate: string;
  compoundingFrequency: string;
}

const CustomerCreationForm: React.FC<CustomerCreationFormProps> = ({ 
  onCustomerCreated, 
  onClose, 
  open 
}) => {
  const [step, setStep] = useState(1);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  
  const [customerForm, setCustomerForm] = useState({
    name: '',
    email: '',
    phone: '',
    address: '',
    panNumber: '',
    aadharNumber: ''
  });

  const [loanForm, setLoanForm] = useState<LoanForm>({
    loanType: 'HOME_LOAN',
    sanctionAmount: '',
    sanctionedDate: '',
    maturityDate: '',
    initialRate: '',
    compoundingFrequency: 'MONTHLY'
  });

  const [createdCustomer, setCreatedCustomer] = useState<any>(null);

  const handleCustomerSubmit = async () => {
    setLoading(true);
    setError(null);

    try {
      const response = await fetch('/api/v2/customer', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(customerForm)
      });

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Failed to create customer');
      }

      const customer = await response.json();
      setCreatedCustomer(customer);
      setStep(2);
    } catch (err: any) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleLoanSubmit = async () => {
    if (!createdCustomer) return;

    setLoading(true);
    setError(null);

    try {
      const loanRequest = {
        customerId: createdCustomer.customerId,
        ...loanForm,
        sanctionAmount: parseFloat(loanForm.sanctionAmount),
        initialRate: parseFloat(loanForm.initialRate)
      };

      const response = await fetch('/api/v2/loan', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(loanRequest)
      });

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Failed to create loan');
      }

      const loan = await response.json();
      onCustomerCreated({ ...createdCustomer, loan });
      handleClose();
    } catch (err: any) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleClose = () => {
    setStep(1);
    setCustomerForm({
      name: '',
      email: '',
      phone: '',
      address: '',
      panNumber: '',
      aadharNumber: ''
    });
    setLoanForm({
      loanType: 'HOME_LOAN',
      sanctionAmount: '',
      sanctionedDate: '',
      maturityDate: '',
      initialRate: '',
      compoundingFrequency: 'MONTHLY'
    });
    setCreatedCustomer(null);
    setError(null);
    onClose();
  };

  const formatCurrency = (amount: string) => {
    if (!amount) return '';
    const num = parseFloat(amount);
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(num);
  };

  return (
    <Dialog open={open} onClose={handleClose} maxWidth="md" fullWidth>
      <DialogTitle>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          {step === 1 ? <PersonAdd /> : <AccountBalance />}
          {step === 1 ? 'Create New Customer' : 'Create Loan for Customer'}
        </Box>
      </DialogTitle>

      <DialogContent>
        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        {/* Step 1: Customer Creation */}
        {step === 1 && (
          <Box sx={{ mt: 2 }}>
            <Typography variant="h6" gutterBottom>
              Customer Information
            </Typography>
            
            <Grid container spacing={2}>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Full Name"
                  value={customerForm.name}
                  onChange={(e) => setCustomerForm({ ...customerForm, name: e.target.value })}
                  required
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Email"
                  type="email"
                  value={customerForm.email}
                  onChange={(e) => setCustomerForm({ ...customerForm, email: e.target.value })}
                  required
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Phone Number"
                  value={customerForm.phone}
                  onChange={(e) => setCustomerForm({ ...customerForm, phone: e.target.value })}
                  required
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="PAN Number"
                  value={customerForm.panNumber}
                  onChange={(e) => setCustomerForm({ ...customerForm, panNumber: e.target.value })}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Aadhar Number"
                  value={customerForm.aadharNumber}
                  onChange={(e) => setCustomerForm({ ...customerForm, aadharNumber: e.target.value })}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Address"
                  multiline
                  rows={3}
                  value={customerForm.address}
                  onChange={(e) => setCustomerForm({ ...customerForm, address: e.target.value })}
                />
              </Grid>
            </Grid>
          </Box>
        )}

        {/* Step 2: Loan Creation */}
        {step === 2 && createdCustomer && (
          <Box sx={{ mt: 2 }}>
            <Alert severity="success" sx={{ mb: 3 }}>
              Customer created successfully: {createdCustomer.name} ({createdCustomer.customerId})
            </Alert>

            <Typography variant="h6" gutterBottom>
              Loan Information
            </Typography>
            
            <Grid container spacing={2}>
              <Grid item xs={12} sm={6}>
                <FormControl fullWidth>
                  <InputLabel>Loan Type</InputLabel>
                  <Select
                    value={loanForm.loanType}
                    onChange={(e) => setLoanForm({ ...loanForm, loanType: e.target.value })}
                  >
                    <MenuItem value="HOME_LOAN">Home Loan</MenuItem>
                    <MenuItem value="PERSONAL_LOAN">Personal Loan</MenuItem>
                    <MenuItem value="CAR_LOAN">Car Loan</MenuItem>
                    <MenuItem value="BUSINESS_LOAN">Business Loan</MenuItem>
                  </Select>
                </FormControl>
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Sanction Amount"
                  type="number"
                  value={loanForm.sanctionAmount}
                  onChange={(e) => setLoanForm({ ...loanForm, sanctionAmount: e.target.value })}
                  helperText={loanForm.sanctionAmount ? formatCurrency(loanForm.sanctionAmount) : ''}
                  required
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Sanctioned Date"
                  type="date"
                  value={loanForm.sanctionedDate}
                  onChange={(e) => setLoanForm({ ...loanForm, sanctionedDate: e.target.value })}
                  InputLabelProps={{ shrink: true }}
                  required
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Maturity Date"
                  type="date"
                  value={loanForm.maturityDate}
                  onChange={(e) => setLoanForm({ ...loanForm, maturityDate: e.target.value })}
                  InputLabelProps={{ shrink: true }}
                  required
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Initial Interest Rate (%)"
                  type="number"
                  inputProps={{ step: 0.01, min: 0, max: 50 }}
                  value={loanForm.initialRate}
                  onChange={(e) => setLoanForm({ ...loanForm, initialRate: e.target.value })}
                  required
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <FormControl fullWidth>
                  <InputLabel>Compounding Frequency</InputLabel>
                  <Select
                    value={loanForm.compoundingFrequency}
                    onChange={(e) => setLoanForm({ ...loanForm, compoundingFrequency: e.target.value })}
                  >
                    <MenuItem value="MONTHLY">Monthly</MenuItem>
                    <MenuItem value="QUARTERLY">Quarterly</MenuItem>
                    <MenuItem value="HALF_YEARLY">Half Yearly</MenuItem>
                    <MenuItem value="YEARLY">Yearly</MenuItem>
                  </Select>
                </FormControl>
              </Grid>
            </Grid>

            <Divider sx={{ my: 3 }} />

            <Typography variant="subtitle1" gutterBottom>
              Loan Summary
            </Typography>
            <Grid container spacing={2}>
              <Grid item xs={6}>
                <Typography variant="body2" color="text.secondary">
                  Customer: {createdCustomer.name}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Customer ID: {createdCustomer.customerId}
                </Typography>
              </Grid>
              <Grid item xs={6}>
                <Typography variant="body2" color="text.secondary">
                  Loan Type: {loanForm.loanType.replace('_', ' ')}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Amount: {loanForm.sanctionAmount ? formatCurrency(loanForm.sanctionAmount) : 'Not specified'}
                </Typography>
              </Grid>
            </Grid>
          </Box>
        )}
      </DialogContent>

      <DialogActions>
        <Button onClick={handleClose} disabled={loading}>
          Cancel
        </Button>
        
        {step === 1 && (
          <Button
            onClick={handleCustomerSubmit}
            variant="contained"
            disabled={loading || !customerForm.name || !customerForm.email || !customerForm.phone}
            startIcon={loading ? <CircularProgress size={20} /> : <PersonAdd />}
          >
            {loading ? 'Creating Customer...' : 'Create Customer'}
          </Button>
        )}
        
        {step === 2 && (
          <Box sx={{ display: 'flex', gap: 1 }}>
            <Button
              onClick={() => setStep(1)}
              disabled={loading}
            >
              Back to Customer
            </Button>
            <Button
              onClick={handleLoanSubmit}
              variant="contained"
              disabled={loading || !loanForm.sanctionAmount || !loanForm.sanctionedDate || !loanForm.maturityDate || !loanForm.initialRate}
              startIcon={loading ? <CircularProgress size={20} /> : <AccountBalance />}
            >
              {loading ? 'Creating Loan...' : 'Create Loan'}
            </Button>
          </Box>
        )}
      </DialogActions>
    </Dialog>
  );
};

export default CustomerCreationForm;

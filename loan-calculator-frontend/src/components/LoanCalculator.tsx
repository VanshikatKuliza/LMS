import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  TextField,
  Button,
  Grid,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Alert,
  Paper,
  Divider,
  CircularProgress
} from '@mui/material';
import { Calculate, AccountBalance } from '@mui/icons-material';

interface LoanCalculationResult {
  loanId: string;
  success: boolean;
  message: string;
  summary: {
    principal: number;
    tenure: number;
    monthlyEMI: number;
    totalAmount: number;
    totalInterest: number;
  };
}

const LoanCalculator: React.FC = () => {
  const [formData, setFormData] = useState({
    principal: '',
    tenure: '',
    annualRate: '9',
    compoundingFrequency: 'MONTHLY',
    startYear: '2025',
    startMonth: '1',
    startDay: '1',
    option: '1'
  });

  const [result, setResult] = useState<LoanCalculationResult | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleInputChange = (field: string, value: string) => {
    setFormData(prev => ({
      ...prev,
      [field]: value
    }));
    setError(null);
  };

  const calculateLoan = async () => {
    // Validate required fields
    if (!formData.principal || !formData.tenure) {
      setError('Please enter both principal amount and tenure');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const requestData = {
        principal: parseFloat(formData.principal),
        tenure: parseInt(formData.tenure),
        startYear: parseInt(formData.startYear),
        startMonth: parseInt(formData.startMonth),
        startDay: parseInt(formData.startDay),
        compoundingFrequency: formData.compoundingFrequency,
        option: parseInt(formData.option),
        ratePhases: [{
          months: parseInt(formData.tenure),
          annualRate: parseFloat(formData.annualRate),
          moratoriumMonths: 0,
          moratoriumType: 0,
          partialEMI: 0
        }],
        disbursalSchedule: [{
          id: "1",
          amount: parseFloat(formData.principal),
          disbursalDay: parseInt(formData.startDay),
          disbursalMonth: parseInt(formData.startMonth),
          disbursalYear: parseInt(formData.startYear),
          description: "Initial disbursal"
        }]
      };

      console.log('Sending request:', requestData);

      const response = await fetch('/api/loan/calculate', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(requestData)
      });

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }

      const data = await response.json();
      console.log('Received response:', data);
      
      setResult(data);
    } catch (err) {
      console.error('Calculation error:', err);
      setError(`Failed to calculate loan: ${err instanceof Error ? err.message : 'Unknown error'}`);
    } finally {
      setLoading(false);
    }
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(amount);
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h4" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
        <AccountBalance />
        EMI Loan Calculator
      </Typography>

      <Grid container spacing={3}>
        {/* Input Form */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Loan Parameters
              </Typography>

              <Grid container spacing={2}>
                <Grid item xs={12}>
                  <TextField
                    fullWidth
                    label="Principal Amount (₹)"
                    type="number"
                    value={formData.principal}
                    onChange={(e) => handleInputChange('principal', e.target.value)}
                    placeholder="e.g., 500000"
                    inputProps={{ min: 1000, step: 1000 }}
                  />
                </Grid>

                <Grid item xs={12}>
                  <TextField
                    fullWidth
                    label="Tenure (Months)"
                    type="number"
                    value={formData.tenure}
                    onChange={(e) => handleInputChange('tenure', e.target.value)}
                    placeholder="e.g., 120"
                    inputProps={{ min: 1, max: 480 }}
                  />
                </Grid>

                <Grid item xs={12}>
                  <TextField
                    fullWidth
                    label="Annual Interest Rate (%)"
                    type="number"
                    value={formData.annualRate}
                    onChange={(e) => handleInputChange('annualRate', e.target.value)}
                    placeholder="e.g., 9.5"
                    inputProps={{ min: 0.1, max: 50, step: 0.1 }}
                  />
                </Grid>

                <Grid item xs={12}>
                  <FormControl fullWidth>
                    <InputLabel>Compounding Frequency</InputLabel>
                    <Select
                      value={formData.compoundingFrequency}
                      onChange={(e) => handleInputChange('compoundingFrequency', e.target.value)}
                    >
                      <MenuItem value="MONTHLY">Monthly</MenuItem>
                      <MenuItem value="QUARTERLY">Quarterly</MenuItem>
                      <MenuItem value="HALF_YEARLY">Half Yearly</MenuItem>
                      <MenuItem value="YEARLY">Yearly</MenuItem>
                    </Select>
                  </FormControl>
                </Grid>

                <Grid item xs={4}>
                  <TextField
                    fullWidth
                    label="Start Year"
                    type="number"
                    value={formData.startYear}
                    onChange={(e) => handleInputChange('startYear', e.target.value)}
                    inputProps={{ min: 2020, max: 2030 }}
                  />
                </Grid>

                <Grid item xs={4}>
                  <TextField
                    fullWidth
                    label="Start Month"
                    type="number"
                    value={formData.startMonth}
                    onChange={(e) => handleInputChange('startMonth', e.target.value)}
                    inputProps={{ min: 1, max: 12 }}
                  />
                </Grid>

                <Grid item xs={4}>
                  <TextField
                    fullWidth
                    label="Start Day"
                    type="number"
                    value={formData.startDay}
                    onChange={(e) => handleInputChange('startDay', e.target.value)}
                    inputProps={{ min: 1, max: 31 }}
                  />
                </Grid>

                <Grid item xs={12}>
                  <Button
                    fullWidth
                    variant="contained"
                    size="large"
                    onClick={calculateLoan}
                    disabled={loading || !formData.principal || !formData.tenure}
                    startIcon={loading ? <CircularProgress size={20} /> : <Calculate />}
                    sx={{ mt: 2 }}
                  >
                    {loading ? 'Calculating...' : 'Calculate EMI'}
                  </Button>
                </Grid>
              </Grid>
            </CardContent>
          </Card>
        </Grid>

        {/* Results */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Calculation Results
              </Typography>

              {error && (
                <Alert severity="error" sx={{ mb: 2 }}>
                  {error}
                </Alert>
              )}

              {result && result.success ? (
                <Box>
                  <Alert severity="success" sx={{ mb: 2 }}>
                    Loan calculated successfully! ID: {result.loanId}
                  </Alert>

                  <Paper sx={{ p: 2, bgcolor: 'grey.50' }}>
                    <Grid container spacing={2}>
                      <Grid item xs={6}>
                        <Typography variant="body2" color="text.secondary">
                          Principal Amount
                        </Typography>
                        <Typography variant="h6">
                          {formatCurrency(result.summary.principal)}
                        </Typography>
                      </Grid>

                      <Grid item xs={6}>
                        <Typography variant="body2" color="text.secondary">
                          Tenure
                        </Typography>
                        <Typography variant="h6">
                          {result.summary.tenure} months
                        </Typography>
                      </Grid>

                      <Grid item xs={12}>
                        <Divider sx={{ my: 1 }} />
                      </Grid>

                      <Grid item xs={12}>
                        <Typography variant="body2" color="text.secondary">
                          Monthly EMI
                        </Typography>
                        <Typography variant="h4" color="primary" sx={{ fontWeight: 'bold' }}>
                          {formatCurrency(result.summary.monthlyEMI)}
                        </Typography>
                      </Grid>

                      <Grid item xs={12}>
                        <Divider sx={{ my: 1 }} />
                      </Grid>

                      <Grid item xs={6}>
                        <Typography variant="body2" color="text.secondary">
                          Total Amount
                        </Typography>
                        <Typography variant="h6">
                          {formatCurrency(result.summary.totalAmount)}
                        </Typography>
                      </Grid>

                      <Grid item xs={6}>
                        <Typography variant="body2" color="text.secondary">
                          Total Interest
                        </Typography>
                        <Typography variant="h6" color="error">
                          {formatCurrency(result.summary.totalInterest)}
                        </Typography>
                      </Grid>
                    </Grid>
                  </Paper>

                  <Box sx={{ mt: 2 }}>
                    <Button
                      variant="outlined"
                      onClick={() => {
                        if (result.loanId) {
                          window.open(`/api/loan/${result.loanId}/schedule`, '_blank');
                        }
                      }}
                      sx={{ mr: 1 }}
                    >
                      View Schedule
                    </Button>
                    <Button
                      variant="outlined"
                      onClick={() => {
                        if (result.loanId) {
                          window.open(`/api/loan/${result.loanId}/summary`, '_blank');
                        }
                      }}
                    >
                      View Summary
                    </Button>
                  </Box>
                </Box>
              ) : (
                <Typography color="text.secondary">
                  Enter loan parameters and click "Calculate EMI" to see results
                </Typography>
              )}
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
};

export default LoanCalculator;

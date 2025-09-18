import React, { useState } from 'react';
import {
  Card,
  CardContent,
  Typography,
  Grid,
  Paper,
  Box,
  Divider,
  Alert,
  Chip,
  Button,
} from '@mui/material';
import { Description as DescriptionIcon } from '@mui/icons-material';
import { useSelector } from 'react-redux';
import { RootState } from '../store/store';
import KeyFactSheet from './KeyFactSheet';

const LoanSummary: React.FC = () => {
  const { currentLoan, charges, formData, amortizationSchedule } = useSelector((state: RootState) => state.loan);
  const [keyFactSheetOpen, setKeyFactSheetOpen] = useState(false);

  const formatCurrency = (amount: number) => {
    return `₹${amount.toLocaleString('en-IN', { maximumFractionDigits: 0 })}`;
  };

  if (!currentLoan) {
    return (
      <Card>
        <CardContent>
          <Typography variant="h5" gutterBottom>
            Loan Summary
          </Typography>
          <Alert severity="info">
            Please calculate a loan first to view the summary.
          </Alert>
        </CardContent>
      </Card>
    );
  }

  if (currentLoan.status === 'ERROR') {
    return (
      <Card>
        <CardContent>
          <Typography variant="h5" gutterBottom>
            Loan Summary
          </Typography>
          <Alert severity="error">
            {currentLoan.message}
          </Alert>
        </CardContent>
      </Card>
    );
  }

  const { summary } = currentLoan;
  const totalCharges = charges.reduce((sum, charge) => sum + charge.amount, 0);
  const upfrontCharges = charges.filter(c => c.type === 'UPFRONT').reduce((sum, charge) => sum + charge.amount, 0);
  const emiCharges = charges.filter(c => c.type === 'WITH_EMI').reduce((sum, charge) => sum + charge.amount, 0);
  const totalCostToCustomer = summary.totalAmountPaid + totalCharges;

  const effectiveRate = formData.benchmark + formData.spread;

  return (
    <Card>
      <CardContent>
        <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
          <Typography variant="h5">
            Loan Summary
          </Typography>
          <Box display="flex" gap={2} alignItems="center">
            <Button
              variant="outlined"
              startIcon={<DescriptionIcon />}
              onClick={() => setKeyFactSheetOpen(true)}
              color="primary"
            >
              Key Fact Sheet
            </Button>
            <Chip
              label={`${effectiveRate.toFixed(2)}% Interest Rate`}
              color="primary"
              variant="outlined"
            />
          </Box>
        </Box>

        <Grid container spacing={3}>
          {/* Loan Details */}
          <Grid item xs={12} md={6}>
            <Paper sx={{ p: 2 }}>
              <Typography variant="h6" gutterBottom color="primary">
                Loan Details
              </Typography>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography variant="body2">Principal Amount:</Typography>
                <Typography variant="body2" fontWeight="medium">
                  {formatCurrency(summary.totalPrincipal)}
                </Typography>
              </Box>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography variant="body2">Tenure:</Typography>
                <Typography variant="body2" fontWeight="medium">
                  {formData.tenure} months
                </Typography>
              </Box>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography variant="body2">Loan Type:</Typography>
                <Typography variant="body2" fontWeight="medium">
                  {formData.loanType === 1 ? 'Fixed Tenure' : 'Fixed EMI'}
                </Typography>
              </Box>
              <Box display="flex" justifyContent="space-between">
                <Typography variant="body2">Compounding:</Typography>
                <Typography variant="body2" fontWeight="medium">
                  {formData.compoundingFrequency}
                </Typography>
              </Box>
            </Paper>
          </Grid>

          {/* Interest Breakdown */}
          <Grid item xs={12} md={6}>
            <Paper sx={{ p: 2 }}>
              <Typography variant="h6" gutterBottom color="error.main">
                Interest Breakdown
              </Typography>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography variant="body2">Regular EMI Interest:</Typography>
                <Typography variant="body2" fontWeight="medium">
                  {formatCurrency(summary.regularEmiInterestPaid)}
                </Typography>
              </Box>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography variant="body2">Pre-EMI Interest:</Typography>
                <Typography variant="body2" fontWeight="medium">
                  {formatCurrency(summary.preEmiInterestPaid || 0)}
                </Typography>
              </Box>
              <Divider sx={{ my: 1 }} />
              <Box display="flex" justifyContent="space-between">
                <Typography variant="body1" fontWeight="medium">Total Interest:</Typography>
                <Typography variant="body1" fontWeight="bold" color="error.main">
                  {formatCurrency(summary.totalInterest)}
                </Typography>
              </Box>
            </Paper>
          </Grid>

          {/* Payment Summary */}
          <Grid item xs={12} md={6}>
            <Paper sx={{ p: 2 }}>
              <Typography variant="h6" gutterBottom color="success.main">
                Payment Summary
              </Typography>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography variant="body2">Total Principal:</Typography>
                <Typography variant="body2" fontWeight="medium">
                  {formatCurrency(summary.totalPrincipal)}
                </Typography>
              </Box>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography variant="body2">Total Interest:</Typography>
                <Typography variant="body2" fontWeight="medium">
                  {formatCurrency(summary.totalInterest)}
                </Typography>
              </Box>
              {summary.balloonPayment > 0 && (
                <Box display="flex" justifyContent="space-between" mb={1}>
                  <Typography variant="body2">Balloon Payment:</Typography>
                  <Typography variant="body2" fontWeight="medium">
                    {formatCurrency(summary.balloonPayment)}
                  </Typography>
                </Box>
              )}
              <Divider sx={{ my: 1 }} />
              <Box display="flex" justifyContent="space-between">
                <Typography variant="body1" fontWeight="medium">Total Loan Cost:</Typography>
                <Typography variant="body1" fontWeight="bold" color="success.main">
                  {formatCurrency(summary.totalAmountPaid)}
                </Typography>
              </Box>
            </Paper>
          </Grid>

          {/* Charges Summary */}
          <Grid item xs={12} md={6}>
            <Paper sx={{ p: 2 }}>
              <Typography variant="h6" gutterBottom color="warning.main">
                Additional Charges
              </Typography>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography variant="body2">Upfront Charges:</Typography>
                <Typography variant="body2" fontWeight="medium">
                  {formatCurrency(upfrontCharges)}
                </Typography>
              </Box>
              <Box display="flex" justifyContent="space-between" mb={1}>
                <Typography variant="body2">With EMI Charges:</Typography>
                <Typography variant="body2" fontWeight="medium">
                  {formatCurrency(emiCharges)}
                </Typography>
              </Box>
              <Divider sx={{ my: 1 }} />
              <Box display="flex" justifyContent="space-between">
                <Typography variant="body1" fontWeight="medium">Total Charges:</Typography>
                <Typography variant="body1" fontWeight="bold" color="warning.main">
                  {formatCurrency(totalCharges)}
                </Typography>
              </Box>
            </Paper>
          </Grid>

          {/* Total Cost to Customer */}
          <Grid item xs={12}>
            <Paper sx={{ p: 3, bgcolor: 'primary.light', color: 'primary.contrastText' }}>
              <Box display="flex" justifyContent="space-between" alignItems="center">
                <Box>
                  <Typography variant="h5" fontWeight="bold">
                    Total Cost to Customer
                  </Typography>
                  <Typography variant="body2" sx={{ opacity: 0.8 }}>
                    Loan Amount + Interest + All Charges
                  </Typography>
                </Box>
                <Typography variant="h4" fontWeight="bold">
                  {formatCurrency(totalCostToCustomer)}
                </Typography>
              </Box>
            </Paper>
          </Grid>

          {/* Key Metrics */}
          <Grid item xs={12}>
            <Grid container spacing={2}>
              <Grid item xs={12} sm={6} md={3}>
                <Paper sx={{ p: 2, textAlign: 'center' }}>
                  <Typography variant="h6" color="primary">
                    {((summary.totalInterest / summary.totalPrincipal) * 100).toFixed(1)}%
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Interest to Principal Ratio
                  </Typography>
                </Paper>
              </Grid>
              <Grid item xs={12} sm={6} md={3}>
                <Paper sx={{ p: 2, textAlign: 'center' }}>
                  <Typography variant="h6" color="success.main">
                    {formatCurrency(summary.totalAmountPaid / formData.tenure)}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Average Monthly Payment
                  </Typography>
                </Paper>
              </Grid>
              <Grid item xs={12} sm={6} md={3}>
                <Paper sx={{ p: 2, textAlign: 'center' }}>
                  <Typography variant="h6" color="warning.main">
                    {((totalCharges / summary.totalPrincipal) * 100).toFixed(2)}%
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Charges as % of Principal
                  </Typography>
                </Paper>
              </Grid>
              <Grid item xs={12} sm={6} md={3}>
                <Paper sx={{ p: 2, textAlign: 'center' }}>
                  <Typography variant="h6" color="info.main">
                    {((totalCostToCustomer / summary.totalPrincipal) * 100).toFixed(1)}%
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Total Cost Ratio
                  </Typography>
                </Paper>
              </Grid>
            </Grid>
          </Grid>
        </Grid>

        {/* Key Fact Sheet Dialog */}
        <KeyFactSheet
          open={keyFactSheetOpen}
          onClose={() => setKeyFactSheetOpen(false)}
          loanSummary={summary}
          loanData={formData}
          amortizationSchedule={amortizationSchedule}
        />
      </CardContent>
    </Card>
  );
};

export default LoanSummary;

import React from 'react';
import {
  Card,
  CardContent,
  Typography,
  Grid,
  Box,
  Chip,
  Divider
} from '@mui/material';
import {
  AccountBalance,
  CalendarToday,
  TrendingUp,
  Info
} from '@mui/icons-material';

interface LoanSummaryCardProps {
  loan: {
    loanId: string;
    customerId: string;
    sanctionAmount: number;
    sanctionDate: string;
    tenure: number;
    interestRate: number;
    status: string;
    loanType: string;
    outstandingAmount?: number;
    totalDisbursed?: number;
    nextDueDate?: string;
    emi?: number;
  };
}

const LoanSummaryCard: React.FC<LoanSummaryCardProps> = ({ loan }) => {
  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 2
    }).format(amount);
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-IN');
  };

  const getStatusColor = (status: string) => {
    switch (status.toLowerCase()) {
      case 'active':
        return 'success';
      case 'sanctioned':
        return 'info';
      case 'closed':
        return 'default';
      case 'overdue':
        return 'error';
      case 'pending':
        return 'warning';
      default:
        return 'default';
    }
  };

  return (
    <Card sx={{ mb: 2 }}>
      <CardContent>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <AccountBalance color="primary" />
            <Typography variant="h6">
              Loan Summary
            </Typography>
          </Box>
          <Chip 
            label={loan.status} 
            color={getStatusColor(loan.status) as any}
            variant="outlined"
          />
        </Box>

        <Grid container spacing={3}>
          <Grid item xs={12} md={6}>
            <Box sx={{ mb: 2 }}>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                Loan ID
              </Typography>
              <Typography variant="h6" sx={{ fontFamily: 'monospace' }}>
                {loan.loanId}
              </Typography>
            </Box>

            <Box sx={{ mb: 2 }}>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                Customer ID
              </Typography>
              <Typography variant="body1" sx={{ fontFamily: 'monospace' }}>
                {loan.customerId}
              </Typography>
            </Box>

            <Box sx={{ mb: 2 }}>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                Loan Type
              </Typography>
              <Typography variant="body1">
                {loan.loanType}
              </Typography>
            </Box>
          </Grid>

          <Grid item xs={12} md={6}>
            <Box sx={{ mb: 2 }}>
              <Typography variant="body2" color="text.secondary" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                <AccountBalance fontSize="small" />
                Sanction Amount
              </Typography>
              <Typography variant="h6" color="primary">
                {formatCurrency(loan.sanctionAmount)}
              </Typography>
            </Box>

            <Box sx={{ mb: 2 }}>
              <Typography variant="body2" color="text.secondary" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                <CalendarToday fontSize="small" />
                Sanction Date
              </Typography>
              <Typography variant="body1">
                {formatDate(loan.sanctionDate)}
              </Typography>
            </Box>

            <Box sx={{ mb: 2 }}>
              <Typography variant="body2" color="text.secondary" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                <TrendingUp fontSize="small" />
                Interest Rate
              </Typography>
              <Typography variant="body1">
                {loan.interestRate}% per annum
              </Typography>
            </Box>
          </Grid>
        </Grid>

        <Divider sx={{ my: 2 }} />

        <Grid container spacing={3}>
          <Grid item xs={6} md={3}>
            <Typography variant="body2" color="text.secondary" gutterBottom>
              Tenure
            </Typography>
            <Typography variant="h6">
              {loan.tenure} months
            </Typography>
          </Grid>

          {loan.totalDisbursed !== undefined && (
            <Grid item xs={6} md={3}>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                Total Disbursed
              </Typography>
              <Typography variant="h6" color="success.main">
                {formatCurrency(loan.totalDisbursed)}
              </Typography>
            </Grid>
          )}

          {loan.outstandingAmount !== undefined && (
            <Grid item xs={6} md={3}>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                Outstanding
              </Typography>
              <Typography variant="h6" color="warning.main">
                {formatCurrency(loan.outstandingAmount)}
              </Typography>
            </Grid>
          )}

          {loan.emi !== undefined && (
            <Grid item xs={6} md={3}>
              <Typography variant="body2" color="text.secondary" gutterBottom>
                EMI Amount
              </Typography>
              <Typography variant="h6">
                {formatCurrency(loan.emi)}
              </Typography>
            </Grid>
          )}
        </Grid>

        {loan.nextDueDate && (
          <Box sx={{ mt: 2, p: 2, bgcolor: 'info.light', borderRadius: 1 }}>
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
              <Info color="info" />
              <Typography variant="body2" color="info.dark">
                Next Due Date: {formatDate(loan.nextDueDate)}
              </Typography>
            </Box>
          </Box>
        )}
      </CardContent>
    </Card>
  );
};

export default LoanSummaryCard;

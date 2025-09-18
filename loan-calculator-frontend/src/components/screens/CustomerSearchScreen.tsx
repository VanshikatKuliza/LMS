import React, { useState, useEffect } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  TextField,
  Button,
  Grid,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Chip,
  Alert,
  CircularProgress
} from '@mui/material';
import { Search, AccountBalance } from '@mui/icons-material';

interface Loan {
  loanId: string;
  sanctionAmount: number;
  totalDisbursed: number;
  outstandingPrincipal: number;
  status: string;
  loanType: string;
  sanctionedDate: string;
  maturityDate: string;
  currentRate: number;
}

interface CustomerSearchScreenProps {
  selectedLoan: any;
  onLoanSelect: (loan: any) => void;
  customerId: string;
}

const CustomerSearchScreen: React.FC<CustomerSearchScreenProps> = ({
  selectedLoan,
  onLoanSelect,
  customerId: initialCustomerId
}) => {
  const [customerId, setCustomerId] = useState(initialCustomerId || '');
  const [loans, setLoans] = useState<Loan[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [customerInfo, setCustomerInfo] = useState<any>(null);

  useEffect(() => {
    if (initialCustomerId) {
      setCustomerId(initialCustomerId);
      fetchCustomerLoans(initialCustomerId);
    }
  }, [initialCustomerId]);

  const fetchCustomerLoans = async (custId: string) => {
    if (!custId.trim()) return;

    setLoading(true);
    setError(null);

    try {
      // Fetch customer info
      const customerResponse = await fetch(`/api/v2/customer/${custId}`);
      if (customerResponse.ok) {
        const customer = await customerResponse.json();
        setCustomerInfo(customer);
      }

      // Fetch customer loans
      const loansResponse = await fetch(`/api/v2/customer/${custId}/loans`);
      if (!loansResponse.ok) {
        throw new Error('No loans found for this customer');
      }

      const loansData = await loansResponse.json();
      setLoans(Array.isArray(loansData) ? loansData : [loansData]);

      // Auto-select if only one loan
      if (loansData.length === 1) {
        handleLoanSelect(loansData[0]);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to fetch customer data');
      setLoans([]);
      setCustomerInfo(null);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = () => {
    fetchCustomerLoans(customerId);
  };

  const handleLoanSelect = (loan: Loan) => {
    onLoanSelect({
      loanId: loan.loanId,
      customerId: customerId,
      sanctionAmount: loan.sanctionAmount,
      status: loan.status,
      loanType: loan.loanType
    });
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(amount);
  };

  const getStatusColor = (status: string) => {
    switch (status.toLowerCase()) {
      case 'active': return 'success';
      case 'pending': return 'warning';
      case 'closed': return 'default';
      case 'overdue': return 'error';
      default: return 'default';
    }
  };

  return (
    <Box>
      <Typography variant="h4" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
        <Search />
        Customer Search & Loan Selection
      </Typography>

      {/* Search Section */}
      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Search Customer
          </Typography>
          <Grid container spacing={2} alignItems="center">
            <Grid item xs={12} md={8}>
              <TextField
                fullWidth
                label="Customer ID"
                placeholder="Enter Customer ID (e.g., CUST001)"
                value={customerId}
                onChange={(e) => setCustomerId(e.target.value)}
                variant="outlined"
              />
            </Grid>
            <Grid item xs={12} md={4}>
              <Button
                fullWidth
                variant="contained"
                size="large"
                onClick={handleSearch}
                disabled={loading || !customerId.trim()}
                startIcon={loading ? <CircularProgress size={20} /> : <Search />}
              >
                {loading ? 'Searching...' : 'Fetch Loans'}
              </Button>
            </Grid>
          </Grid>
        </CardContent>
      </Card>

      {/* Error Alert */}
      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      {/* Customer Info */}
      {customerInfo && (
        <Card sx={{ mb: 3 }}>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Customer Information
            </Typography>
            <Grid container spacing={2}>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Name</Typography>
                <Typography variant="body1">{customerInfo.name}</Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Email</Typography>
                <Typography variant="body1">{customerInfo.email}</Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Phone</Typography>
                <Typography variant="body1">{customerInfo.phone}</Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Status</Typography>
                <Chip 
                  label={customerInfo.isActive ? 'Active' : 'Inactive'} 
                  color={customerInfo.isActive ? 'success' : 'default'} 
                  size="small" 
                />
              </Grid>
            </Grid>
          </CardContent>
        </Card>
      )}

      {/* Loans Table */}
      {loans.length > 0 && (
        <Card>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Customer Loans ({loans.length})
            </Typography>
            <TableContainer component={Paper} variant="outlined">
              <Table>
                <TableHead>
                  <TableRow>
                    <TableCell>Loan ID</TableCell>
                    <TableCell>Type</TableCell>
                    <TableCell>Sanctioned Amount</TableCell>
                    <TableCell>Disbursed</TableCell>
                    <TableCell>Outstanding</TableCell>
                    <TableCell>Current Rate</TableCell>
                    <TableCell>Status</TableCell>
                    <TableCell>Action</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {loans.map((loan) => (
                    <TableRow 
                      key={loan.loanId}
                      sx={{ 
                        bgcolor: selectedLoan?.loanId === loan.loanId ? 'action.selected' : 'inherit',
                        '&:hover': { bgcolor: 'action.hover' }
                      }}
                    >
                      <TableCell>
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                          <AccountBalance fontSize="small" />
                          {loan.loanId}
                        </Box>
                      </TableCell>
                      <TableCell>{loan.loanType}</TableCell>
                      <TableCell>{formatCurrency(loan.sanctionAmount)}</TableCell>
                      <TableCell>{formatCurrency(loan.totalDisbursed)}</TableCell>
                      <TableCell>{formatCurrency(loan.outstandingPrincipal)}</TableCell>
                      <TableCell>{loan.currentRate}%</TableCell>
                      <TableCell>
                        <Chip 
                          label={loan.status} 
                          color={getStatusColor(loan.status) as any} 
                          size="small" 
                        />
                      </TableCell>
                      <TableCell>
                        <Button
                          variant={selectedLoan?.loanId === loan.loanId ? "contained" : "outlined"}
                          size="small"
                          onClick={() => handleLoanSelect(loan)}
                        >
                          {selectedLoan?.loanId === loan.loanId ? "Selected" : "Select"}
                        </Button>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          </CardContent>
        </Card>
      )}

      {/* No Results */}
      {!loading && customerId && loans.length === 0 && !error && (
        <Card>
          <CardContent sx={{ textAlign: 'center', py: 6 }}>
            <AccountBalance sx={{ fontSize: 64, color: 'text.secondary', mb: 2 }} />
            <Typography variant="h6" gutterBottom>
              No Loans Found
            </Typography>
            <Typography color="text.secondary">
              No loans found for Customer ID: {customerId}
            </Typography>
          </CardContent>
        </Card>
      )}

      {/* Instructions */}
      {!customerId && (
        <Card>
          <CardContent sx={{ textAlign: 'center', py: 6 }}>
            <Search sx={{ fontSize: 64, color: 'text.secondary', mb: 2 }} />
            <Typography variant="h6" gutterBottom>
              Search for Customer
            </Typography>
            <Typography color="text.secondary">
              Enter a Customer ID to view their loans and select one for management.
            </Typography>
          </CardContent>
        </Card>
      )}
    </Box>
  );
};

export default CustomerSearchScreen;

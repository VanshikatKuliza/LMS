import React, { useState, useEffect } from 'react';
import {
  Box,
  TextField,
  Button,
  Card,
  CardContent,
  Typography,
  List,
  ListItem,
  ListItemText,
  ListItemButton,
  Chip,
  Grid,
  Alert,
  CircularProgress,
  Fab
} from '@mui/material';
import { Search, Person, AccountBalance, Add } from '@mui/icons-material';
import CustomerCreationForm from './CustomerCreationForm';

interface Customer {
  customerId: string;
  name: string;
  email: string;
  phone: string;
  address?: string;
  isActive: boolean;
}

interface Loan {
  loanId: string;
  sanctionAmount: number;
  totalDisbursed: number;
  outstandingPrincipal: number;
  status: string;
  loanType: string;
  sanctionedDate: string;
}

interface CustomerSearchProps {
  onCustomerSelect: (customer: Customer) => void;
  onLoanSelect: (loanId: string) => void;
}

const CustomerSearch: React.FC<CustomerSearchProps> = ({ onCustomerSelect, onLoanSelect }) => {
  const [searchTerm, setSearchTerm] = useState('');
  const [customers, setCustomers] = useState<Customer[]>([]);
  const [selectedCustomer, setSelectedCustomer] = useState<Customer | null>(null);
  const [customerLoans, setCustomerLoans] = useState<Loan[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [createCustomerOpen, setCreateCustomerOpen] = useState(false);

  const searchCustomers = async () => {
    if (!searchTerm.trim()) return;
    
    setLoading(true);
    setError(null);
    
    try {
      const response = await fetch(`/api/v2/customer/search?q=${encodeURIComponent(searchTerm)}`);
      if (!response.ok) throw new Error('Search failed');
      
      const data = await response.json();
      setCustomers(data);
    } catch (err) {
      setError('Failed to search customers');
      console.error('Search error:', err);
    } finally {
      setLoading(false);
    }
  };

  const selectCustomer = async (customer: Customer) => {
    setSelectedCustomer(customer);
    onCustomerSelect(customer);
    
    // Fetch customer's loans
    try {
      const response = await fetch(`/api/v2/customer/${customer.customerId}/loans`);
      if (!response.ok) throw new Error('Failed to fetch loans');
      
      const loans = await response.json();
      setCustomerLoans(loans);
    } catch (err) {
      setError('Failed to fetch customer loans');
      console.error('Loan fetch error:', err);
    }
  };

  const handleKeyPress = (event: React.KeyboardEvent) => {
    if (event.key === 'Enter') {
      searchCustomers();
    }
  };

  const handleCustomerCreated = (customerData: any) => {
    // Add the new customer to the list and select it
    const newCustomer = customerData.loan ? customerData : customerData;
    setCustomers(prev => [newCustomer, ...prev]);
    setSelectedCustomer(newCustomer);
    onCustomerSelect(newCustomer);
    
    // If a loan was created, select it automatically
    if (customerData.loan) {
      setCustomerLoans([customerData.loan]);
      onLoanSelect(customerData.loan.loanId);
    }
    
    setCreateCustomerOpen(false);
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
      case 'closed': return 'default';
      case 'defaulted': return 'error';
      default: return 'warning';
    }
  };

  return (
    <Box sx={{ p: 3, position: 'relative' }}>
      <Typography variant="h5" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
        <Person />
        Customer Search & Loan Management
      </Typography>

      {/* Search Section */}
      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Box sx={{ display: 'flex', gap: 2, alignItems: 'center' }}>
            <TextField
              fullWidth
              label="Search Customer"
              placeholder="Enter Customer ID, Name, Email, or Phone"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              onKeyPress={handleKeyPress}
              variant="outlined"
            />
            <Button
              variant="contained"
              onClick={searchCustomers}
              disabled={loading || !searchTerm.trim()}
              startIcon={loading ? <CircularProgress size={20} /> : <Search />}
              sx={{ minWidth: 120 }}
            >
              {loading ? 'Searching...' : 'Search'}
            </Button>
          </Box>
        </CardContent>
      </Card>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      <Grid container spacing={3}>
        {/* Customer Results */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Search Results ({customers.length})
              </Typography>
              
              {customers.length === 0 && searchTerm && !loading && (
                <Typography color="text.secondary">
                  No customers found for "{searchTerm}"
                </Typography>
              )}
              
              <List>
                {customers.map((customer) => (
                  <ListItem key={customer.customerId} disablePadding>
                    <ListItemButton
                      onClick={() => selectCustomer(customer)}
                      selected={selectedCustomer?.customerId === customer.customerId}
                    >
                      <ListItemText
                        primary={
                          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                            <Typography variant="subtitle1">
                              {customer.name}
                            </Typography>
                            <Chip
                              label={customer.customerId}
                              size="small"
                              color="primary"
                              variant="outlined"
                            />
                            {!customer.isActive && (
                              <Chip
                                label="Inactive"
                                size="small"
                                color="error"
                                variant="outlined"
                              />
                            )}
                          </Box>
                        }
                        secondary={
                          <Box>
                            <Typography variant="body2" color="text.secondary">
                              {customer.email}
                            </Typography>
                            <Typography variant="body2" color="text.secondary">
                              {customer.phone}
                            </Typography>
                          </Box>
                        }
                      />
                    </ListItemButton>
                  </ListItem>
                ))}
              </List>
            </CardContent>
          </Card>
        </Grid>

        {/* Customer Loans */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                <AccountBalance />
                Customer Loans
                {selectedCustomer && (
                  <Chip
                    label={selectedCustomer.customerId}
                    size="small"
                    color="primary"
                  />
                )}
              </Typography>
              
              {!selectedCustomer && (
                <Typography color="text.secondary">
                  Select a customer to view their loans
                </Typography>
              )}
              
              {selectedCustomer && customerLoans.length === 0 && (
                <Typography color="text.secondary">
                  No loans found for this customer
                </Typography>
              )}
              
              <List>
                {customerLoans.map((loan) => (
                  <ListItem key={loan.loanId} disablePadding>
                    <ListItemButton onClick={() => onLoanSelect(loan.loanId)}>
                      <ListItemText
                        primary={
                          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
                            <Typography variant="subtitle1">
                              {loan.loanId}
                            </Typography>
                            <Chip
                              label={loan.status}
                              size="small"
                              color={getStatusColor(loan.status) as any}
                            />
                            <Chip
                              label={loan.loanType}
                              size="small"
                              variant="outlined"
                            />
                          </Box>
                        }
                        secondary={
                          <Grid container spacing={1}>
                            <Grid item xs={6}>
                              <Typography variant="caption" display="block">
                                Sanctioned: {formatCurrency(loan.sanctionAmount)}
                              </Typography>
                              <Typography variant="caption" display="block">
                                Disbursed: {formatCurrency(loan.totalDisbursed)}
                              </Typography>
                            </Grid>
                            <Grid item xs={6}>
                              <Typography variant="caption" display="block">
                                Outstanding: {formatCurrency(loan.outstandingPrincipal)}
                              </Typography>
                              <Typography variant="caption" display="block">
                                Date: {new Date(loan.sanctionedDate).toLocaleDateString()}
                              </Typography>
                            </Grid>
                          </Grid>
                        }
                      />
                    </ListItemButton>
                  </ListItem>
                ))}
              </List>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Floating Action Button for Creating New Customer */}
      <Fab
        color="primary"
        aria-label="add customer"
        sx={{
          position: 'fixed',
          bottom: 16,
          right: 16,
          zIndex: 1000
        }}
        onClick={() => setCreateCustomerOpen(true)}
      >
        <Add />
      </Fab>

      {/* Customer Creation Dialog */}
      <CustomerCreationForm
        open={createCustomerOpen}
        onClose={() => setCreateCustomerOpen(false)}
        onCustomerCreated={handleCustomerCreated}
      />
    </Box>
  );
};

export default CustomerSearch;

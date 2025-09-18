import React, { useState } from 'react';
import {
  Box,
  TextField,
  Button,
  Card,
  CardContent,
  Typography,
  Alert
} from '@mui/material';
import { Search, Person } from '@mui/icons-material';

interface Customer {
  customerId: string;
  name: string;
  email: string;
  phone: string;
  isActive: boolean;
}

interface CustomerSearchProps {
  onCustomerSelect: (customer: Customer) => void;
  onLoanSelect: (loanId: string) => void;
}

const CustomerSearchSimple: React.FC<CustomerSearchProps> = ({ onCustomerSelect, onLoanSelect }) => {
  const [searchTerm, setSearchTerm] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const searchCustomers = async () => {
    if (!searchTerm.trim()) return;
    
    setLoading(true);
    setError(null);
    
    try {
      // Mock search for now - just select customer without auto-selecting loan
      const mockCustomer: Customer = {
        customerId: 'CUST001',
        name: 'John Doe',
        email: 'john@example.com',
        phone: '+91-9876543210',
        isActive: true
      };
      
      onCustomerSelect(mockCustomer);
      // Don't auto-select a loan - let user choose from available loans
    } catch (err) {
      setError('Search failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h5" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
        <Person />
        Customer Search & Loan Management
      </Typography>

      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Box sx={{ display: 'flex', gap: 2, alignItems: 'center' }}>
            <TextField
              fullWidth
              label="Search Customer"
              placeholder="Enter Customer ID, Name, Email, or Phone"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              variant="outlined"
            />
            <Button
              variant="contained"
              onClick={searchCustomers}
              disabled={loading || !searchTerm.trim()}
              startIcon={<Search />}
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

      <Card>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Search Results
          </Typography>
          <Typography color="text.secondary">
            Enter search terms and click Search to find customers
          </Typography>
        </CardContent>
      </Card>
    </Box>
  );
};

export default CustomerSearchSimple;

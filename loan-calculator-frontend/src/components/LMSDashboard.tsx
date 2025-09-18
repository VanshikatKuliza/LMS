import React, { useState } from 'react';
import { useDispatch } from 'react-redux';
import { setCustomerId } from '../store/loanSlice';
import {
  Box,
  Drawer,
  AppBar,
  Toolbar,
  List,
  Typography,
  Divider,
  ListItem,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  TextField,
  Button,
  Alert,
  Container,
  Paper
} from '@mui/material';
import {
  AccountBalance,
  Search,
  Settings,
  AccountBalanceWallet,
  TrendingUp,
  Receipt,
  Description,
  History,
  Dashboard as DashboardIcon
} from '@mui/icons-material';

// Import screen components
import {
  CustomerSearchScreen,
  LoanConfigScreen,
  DisbursementScreen,
  RateChangesScreen,
  ChargesScreen,
  KFSScreen,
  HistoryScreen
} from './screens';
import ErrorBoundary from './ErrorBoundary';

const drawerWidth = 280;

interface SelectedLoan {
  loanId: string;
  customerId: string;
  sanctionAmount: number;
  status: string;
  loanType: string;
}

const navigationItems = [
  { id: 'customer-search', label: 'Customer Search', icon: <Search />, component: 'CustomerSearchScreen' },
  { id: 'loan-config', label: 'Loan Configuration', icon: <Settings />, component: 'LoanConfigScreen' },
  { id: 'disbursement', label: 'Disbursements', icon: <AccountBalanceWallet />, component: 'DisbursementScreen' },
  { id: 'rate-changes', label: 'Rate Changes', icon: <TrendingUp />, component: 'RateChangesScreen' },
  { id: 'charges', label: 'Charges', icon: <Receipt />, component: 'ChargesScreen' },
  { id: 'kfs', label: 'Key Fact Sheet', icon: <Description />, component: 'KFSScreen' },
  { id: 'history', label: 'Loan History', icon: <History />, component: 'HistoryScreen' }
];

const LMSDashboard: React.FC = () => {
  const dispatch = useDispatch();
  const [activeScreen, setActiveScreen] = useState('customer-search');
  const [selectedLoan, setSelectedLoan] = useState<SelectedLoan | null>(null);
  const [searchCustomerId, setSearchCustomerId] = useState('');
  const [searchError, setSearchError] = useState<string | null>(null);

  const handleLoanSelect = (loan: SelectedLoan) => {
    setSelectedLoan(loan);
    setSearchError(null);
  };

  const handleCustomerSearch = async () => {
    if (!searchCustomerId.trim()) {
      setSearchError('Please enter a Customer ID');
      return;
    }

    try {
      const response = await fetch(`/api/v2/customer/${searchCustomerId}/loans`);
      if (!response.ok) {
        throw new Error('Customer not found or no loans available');
      }
      
      const loans = await response.json();
      if (loans.length === 1) {
        // Auto-select if only one loan
        handleLoanSelect({
          loanId: loans[0].loanId,
          customerId: searchCustomerId,
          sanctionAmount: loans[0].sanctionAmount,
          status: loans[0].status,
          loanType: loans[0].loanType
        });
      }
      // If multiple loans, the CustomerSearchScreen will handle selection
    } catch (error) {
      setSearchError('Failed to fetch customer loans');
    }
  };

  const renderScreen = () => {
    const screenProps = {
      selectedLoan,
      onLoanSelect: handleLoanSelect,
      customerId: searchCustomerId
    };

    switch (activeScreen) {
      case 'customer-search':
        return <CustomerSearchScreen {...screenProps} />;
      case 'loan-config':
        return <LoanConfigScreen {...screenProps} />;
      case 'disbursement':
        return <DisbursementScreen {...screenProps} />;
      case 'rate-changes':
        return <RateChangesScreen {...screenProps} />;
      case 'charges':
        return <ChargesScreen {...screenProps} />;
      case 'kfs':
        return <KFSScreen {...screenProps} />;
      case 'history':
        return <HistoryScreen {...screenProps} />;
      default:
        return <CustomerSearchScreen {...screenProps} />;
    }
  };

  const isLoanRequired = activeScreen !== 'customer-search' && activeScreen !== 'loan-config';

  return (
    <Box sx={{ display: 'flex' }}>
      {/* App Bar */}
      <AppBar
        position="fixed"
        sx={{
          width: `calc(100% - ${drawerWidth}px)`,
          ml: `${drawerWidth}px`,
          bgcolor: 'primary.main'
        }}
      >
        <Toolbar>
          <AccountBalance sx={{ mr: 2 }} />
          <Typography variant="h6" noWrap component="div" sx={{ flexGrow: 1 }}>
            Loan Management System
          </Typography>
          
          {/* Top Search Bar */}
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <TextField
              size="small"
              placeholder="Enter Customer ID"
              value={searchCustomerId}
              onChange={(e) => setSearchCustomerId(e.target.value)}
              sx={{
                bgcolor: 'rgba(255,255,255,0.15)',
                borderRadius: 1,
                '& .MuiInputBase-input': { color: 'white' },
                '& .MuiInputBase-input::placeholder': { color: 'rgba(255,255,255,0.7)' }
              }}
            />
            <Button
              variant="contained"
              color="secondary"
              onClick={() => {
                handleCustomerSearch();
                // Auto-navigate to loan config after search and set customer ID in Redux
                if (searchCustomerId.trim()) {
                  dispatch(setCustomerId(searchCustomerId.trim()));
                  setActiveScreen('loan-config');
                }
              }}
              disabled={!searchCustomerId.trim()}
            >
              Search
            </Button>
          </Box>
          
          {/* Selected Loan Info */}
          {selectedLoan && (
            <Box sx={{ ml: 3, textAlign: 'right' }}>
              <Typography variant="body2">
                Customer: {selectedLoan.customerId}
              </Typography>
              <Typography variant="body2">
                Loan: {selectedLoan.loanId} | {selectedLoan.status}
              </Typography>
            </Box>
          )}
        </Toolbar>
      </AppBar>

      {/* Sidebar */}
      <Drawer
        sx={{
          width: drawerWidth,
          flexShrink: 0,
          '& .MuiDrawer-paper': {
            width: drawerWidth,
            boxSizing: 'border-box',
          },
        }}
        variant="permanent"
        anchor="left"
      >
        <Toolbar>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <DashboardIcon color="primary" />
            <Typography variant="h6" color="primary" fontWeight="bold">
              LMS Dashboard
            </Typography>
          </Box>
        </Toolbar>
        <Divider />
        
        <List>
          {navigationItems.map((item) => (
            <ListItem key={item.id} disablePadding>
              <ListItemButton
                selected={activeScreen === item.id}
                onClick={() => setActiveScreen(item.id)}
                disabled={isLoanRequired && item.id !== 'customer-search' && item.id !== 'loan-config' && !selectedLoan}
              >
                <ListItemIcon>
                  {item.icon}
                </ListItemIcon>
                <ListItemText primary={item.label} />
              </ListItemButton>
            </ListItem>
          ))}
        </List>
      </Drawer>

      {/* Main Content */}
      <Box
        component="main"
        sx={{
          flexGrow: 1,
          bgcolor: 'background.default',
          p: 3,
          width: `calc(100% - ${drawerWidth}px)`
        }}
      >
        <Toolbar />
        
        {/* Error Alert */}
        {searchError && (
          <Alert severity="error" sx={{ mb: 2 }} onClose={() => setSearchError(null)}>
            {searchError}
          </Alert>
        )}

        {/* Loan Required Warning */}
        {isLoanRequired && !selectedLoan && (
          <Container maxWidth="md">
            <Paper sx={{ p: 4, textAlign: 'center' }}>
              <AccountBalance sx={{ fontSize: 64, color: 'text.secondary', mb: 2 }} />
              <Typography variant="h5" gutterBottom>
                No Loan Selected
              </Typography>
              <Typography color="text.secondary" paragraph>
                Please search for a customer and select a loan to access this feature.
              </Typography>
              <Button
                variant="contained"
                onClick={() => setActiveScreen('customer-search')}
                startIcon={<Search />}
              >
                Search Customer
              </Button>
            </Paper>
          </Container>
        )}

        {/* Screen Content */}
        {(!isLoanRequired || selectedLoan) && (
          <ErrorBoundary>
            {renderScreen()}
          </ErrorBoundary>
        )}
      </Box>
    </Box>
  );
};

export default LMSDashboard;

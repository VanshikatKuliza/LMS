import React, { useEffect, useState } from 'react';
import {
  Card,
  CardContent,
  Typography,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  TablePagination,
  Box,
  CircularProgress,
  Alert,
  Chip,
} from '@mui/material';
import { useDispatch, useSelector } from 'react-redux';
import { RootState, AppDispatch } from '../store/store';
import { fetchAmortizationSchedule } from '../store/loanSlice';

const AmortizationSchedule: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();
  const { currentLoan, amortizationSchedule, loading, error } = useSelector((state: RootState) => state.loan);
  
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(12);

  useEffect(() => {
    if (currentLoan?.loanId && currentLoan.status === 'SUCCESS') {
      console.log('=== FRONTEND SCHEDULE DEBUG ===');
      console.log('Fetching schedule for loan ID:', currentLoan.loanId);
      dispatch(fetchAmortizationSchedule(currentLoan.loanId));
    }
  }, [currentLoan, dispatch]);

  const handleChangePage = (event: unknown, newPage: number) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event: React.ChangeEvent<HTMLInputElement>) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  const formatCurrency = (amount: number | undefined) => {
    if (amount === undefined || amount === null || isNaN(amount)) {
      return '₹0';
    }
    return `₹${amount.toLocaleString('en-IN', { maximumFractionDigits: 0 })}`;
  };

  if (!currentLoan) {
    return (
      <Card>
        <CardContent>
          <Typography variant="h5" gutterBottom>
            Amortization Schedule
          </Typography>
          <Alert severity="info">
            Please calculate a loan first to view the amortization schedule.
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
            Amortization Schedule
          </Typography>
          <Alert severity="error">
            {currentLoan.message}
          </Alert>
        </CardContent>
      </Card>
    );
  }

  const paginatedSchedule = amortizationSchedule.slice(
    page * rowsPerPage,
    page * rowsPerPage + rowsPerPage
  );

  return (
    <Card>
      <CardContent>
        <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
          <Typography variant="h5">
            Amortization Schedule
          </Typography>
          <Chip
            label={`${amortizationSchedule.length} payments`}
            color="primary"
            variant="outlined"
          />
        </Box>

        {loading ? (
          <Box display="flex" justifyContent="center" p={4}>
            <CircularProgress />
          </Box>
        ) : error ? (
          <Alert severity="error">{error}</Alert>
        ) : amortizationSchedule.length === 0 ? (
          <Alert severity="info">
            No amortization schedule available.
          </Alert>
        ) : (
          <>
            <TableContainer component={Paper}>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell><strong>Month</strong></TableCell>
                    <TableCell align="right"><strong>Opening Balance</strong></TableCell>
                    <TableCell align="right"><strong>Interest</strong></TableCell>
                    <TableCell align="right"><strong>Principal</strong></TableCell>
                    <TableCell align="right"><strong>EMI Payment</strong></TableCell>
                    <TableCell align="right"><strong>Closing Balance</strong></TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {paginatedSchedule.map((entry, index) => {
                    const isBPIEntry = entry.description && entry.description.includes('BPI-');
                    return (
                    <TableRow 
                      key={index} 
                      hover
                      sx={isBPIEntry ? { backgroundColor: '#fff3e0' } : {}}
                    >
                      <TableCell>
                        <Box display="flex" alignItems="center" gap={1}>
                          <Typography variant="body2" fontWeight="medium">
                            {entry.description || `EMI-${String(entry.month || index + 1).padStart(2, '0')}`}
                          </Typography>
                          {isBPIEntry && (
                            <Chip 
                              label="BPI" 
                              size="small" 
                              color="warning" 
                              variant="outlined"
                            />
                          )}
                        </Box>
                      </TableCell>
                      <TableCell align="right">
                        {formatCurrency(entry.openingBalance)}
                      </TableCell>
                      <TableCell align="right">
                        <Typography color="error.main">
                          {formatCurrency(entry.interest)}
                        </Typography>
                      </TableCell>
                      <TableCell align="right">
                        <Typography color="success.main">
                          {formatCurrency(entry.principalPayment)}
                        </Typography>
                      </TableCell>
                      <TableCell align="right">
                        <Typography 
                          fontWeight="medium" 
                          color={entry.emiPayment === 0 ? "warning.main" : entry.emiPayment < 1000 ? "info.main" : "inherit"}
                        >
                          {formatCurrency(entry.emiPayment)}
                        </Typography>
                      </TableCell>
                      <TableCell align="right">
                        {formatCurrency(entry.closingBalance)}
                      </TableCell>
                    </TableRow>
                    );
                  })}
                </TableBody>
              </Table>
            </TableContainer>

            <TablePagination
              rowsPerPageOptions={[6, 12, 24, 60]}
              component="div"
              count={amortizationSchedule.length}
              rowsPerPage={rowsPerPage}
              page={page}
              onPageChange={handleChangePage}
              onRowsPerPageChange={handleChangeRowsPerPage}
            />
          </>
        )}
      </CardContent>
    </Card>
  );
};

export default AmortizationSchedule;

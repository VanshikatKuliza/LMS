import React, { useState } from 'react';
import {
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Typography,
  Box,
  TablePagination,
  Chip,
  IconButton,
  Tooltip
} from '@mui/material';
import {
  GetApp,
  Visibility,
  VisibilityOff
} from '@mui/icons-material';

interface AmortizationEntry {
  installmentNumber: number;
  dueDate: string;
  openingBalance: number;
  emiAmount: number;
  principalComponent: number;
  interestComponent: number;
  closingBalance: number;
  status?: string;
  paidDate?: string;
  paidAmount?: number;
}

interface AmortizationTableProps {
  schedule: AmortizationEntry[];
  loading?: boolean;
  onDownloadPDF?: () => void;
  title?: string;
}

const AmortizationTable: React.FC<AmortizationTableProps> = ({ 
  schedule, 
  loading = false, 
  onDownloadPDF,
  title = "Amortization Schedule"
}) => {
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [showPaidOnly, setShowPaidOnly] = useState(false);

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

  const getStatusColor = (status?: string) => {
    switch (status?.toLowerCase()) {
      case 'paid':
        return 'success';
      case 'overdue':
        return 'error';
      case 'due':
        return 'warning';
      case 'upcoming':
        return 'info';
      default:
        return 'default';
    }
  };

  const filteredSchedule = showPaidOnly 
    ? schedule.filter(entry => entry.status?.toLowerCase() === 'paid')
    : schedule;

  const paginatedSchedule = filteredSchedule.slice(
    page * rowsPerPage,
    page * rowsPerPage + rowsPerPage
  );

  const handleChangePage = (event: unknown, newPage: number) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event: React.ChangeEvent<HTMLInputElement>) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  const totalEMI = schedule.reduce((sum, entry) => sum + entry.emiAmount, 0);
  const totalPrincipal = schedule.reduce((sum, entry) => sum + entry.principalComponent, 0);
  const totalInterest = schedule.reduce((sum, entry) => sum + entry.interestComponent, 0);
  const paidInstallments = schedule.filter(entry => entry.status?.toLowerCase() === 'paid').length;

  return (
    <Box>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
        <Typography variant="h6">
          {title} ({filteredSchedule.length} installments)
        </Typography>
        <Box sx={{ display: 'flex', gap: 1 }}>
          <Tooltip title={showPaidOnly ? "Show all installments" : "Show paid installments only"}>
            <IconButton 
              onClick={() => setShowPaidOnly(!showPaidOnly)}
              color={showPaidOnly ? "primary" : "default"}
            >
              {showPaidOnly ? <Visibility /> : <VisibilityOff />}
            </IconButton>
          </Tooltip>
          {onDownloadPDF && (
            <Tooltip title="Download PDF">
              <IconButton onClick={onDownloadPDF} color="primary">
                <GetApp />
              </IconButton>
            </Tooltip>
          )}
        </Box>
      </Box>

      {/* Summary Cards */}
      <Box sx={{ display: 'flex', gap: 2, mb: 3, flexWrap: 'wrap' }}>
        <Paper sx={{ p: 2, minWidth: 150 }}>
          <Typography variant="body2" color="text.secondary">Total EMI</Typography>
          <Typography variant="h6">{formatCurrency(totalEMI)}</Typography>
        </Paper>
        <Paper sx={{ p: 2, minWidth: 150 }}>
          <Typography variant="body2" color="text.secondary">Total Principal</Typography>
          <Typography variant="h6" color="success.main">{formatCurrency(totalPrincipal)}</Typography>
        </Paper>
        <Paper sx={{ p: 2, minWidth: 150 }}>
          <Typography variant="body2" color="text.secondary">Total Interest</Typography>
          <Typography variant="h6" color="warning.main">{formatCurrency(totalInterest)}</Typography>
        </Paper>
        <Paper sx={{ p: 2, minWidth: 150 }}>
          <Typography variant="body2" color="text.secondary">Paid Installments</Typography>
          <Typography variant="h6">{paidInstallments} / {schedule.length}</Typography>
        </Paper>
      </Box>

      <TableContainer component={Paper}>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell><strong>Installment #</strong></TableCell>
              <TableCell><strong>Due Date</strong></TableCell>
              <TableCell align="right"><strong>Opening Balance</strong></TableCell>
              <TableCell align="right"><strong>EMI Amount</strong></TableCell>
              <TableCell align="right"><strong>Principal</strong></TableCell>
              <TableCell align="right"><strong>Interest</strong></TableCell>
              <TableCell align="right"><strong>Closing Balance</strong></TableCell>
              <TableCell><strong>Status</strong></TableCell>
              <TableCell><strong>Paid Date</strong></TableCell>
              <TableCell align="right"><strong>Paid Amount</strong></TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {paginatedSchedule.map((entry) => (
              <TableRow 
                key={entry.installmentNumber}
                sx={{ 
                  '&:nth-of-type(odd)': { bgcolor: 'action.hover' },
                  ...(entry.status?.toLowerCase() === 'overdue' && { 
                    bgcolor: 'error.light', 
                    '&:hover': { bgcolor: 'error.main' } 
                  })
                }}
              >
                <TableCell>{entry.installmentNumber}</TableCell>
                <TableCell>{formatDate(entry.dueDate)}</TableCell>
                <TableCell align="right">{formatCurrency(entry.openingBalance)}</TableCell>
                <TableCell align="right" sx={{ fontWeight: 'bold' }}>
                  {formatCurrency(entry.emiAmount)}
                </TableCell>
                <TableCell align="right" sx={{ color: 'success.main' }}>
                  {formatCurrency(entry.principalComponent)}
                </TableCell>
                <TableCell align="right" sx={{ color: 'warning.main' }}>
                  {formatCurrency(entry.interestComponent)}
                </TableCell>
                <TableCell align="right">{formatCurrency(entry.closingBalance)}</TableCell>
                <TableCell>
                  {entry.status && (
                    <Chip 
                      label={entry.status} 
                      size="small" 
                      color={getStatusColor(entry.status) as any}
                      variant="outlined"
                    />
                  )}
                </TableCell>
                <TableCell>
                  {entry.paidDate ? formatDate(entry.paidDate) : '-'}
                </TableCell>
                <TableCell align="right">
                  {entry.paidAmount ? formatCurrency(entry.paidAmount) : '-'}
                </TableCell>
              </TableRow>
            ))}
            {paginatedSchedule.length === 0 && (
              <TableRow>
                <TableCell colSpan={10} align="center" sx={{ py: 4 }}>
                  <Typography color="text.secondary">
                    {loading ? 'Loading schedule...' : 'No installments found'}
                  </Typography>
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </TableContainer>

      <TablePagination
        rowsPerPageOptions={[5, 10, 25, 50]}
        component="div"
        count={filteredSchedule.length}
        rowsPerPage={rowsPerPage}
        page={page}
        onPageChange={handleChangePage}
        onRowsPerPageChange={handleChangeRowsPerPage}
      />
    </Box>
  );
};

export default AmortizationTable;

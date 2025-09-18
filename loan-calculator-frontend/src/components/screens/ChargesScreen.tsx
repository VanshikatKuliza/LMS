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
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  CircularProgress,
  Switch,
  FormControlLabel
} from '@mui/material';
import { Receipt, Add, Refresh } from '@mui/icons-material';

interface Charge {
  chargeId: number;
  loanId: string;
  chargeType: string;
  amount: number;
  appliedOnDate: string;
  dueDate?: string;
  taxAmount: number;
  remarks?: string;
  isUpfront: boolean;
  createdAt: string;
  createdBy: string;
  paidAmount?: number;
  status?: string;
}

interface ChargesScreenProps {
  selectedLoan: any;
  onLoanSelect: (loan: any) => void;
  customerId: string;
}

const ChargesScreen: React.FC<ChargesScreenProps> = ({
  selectedLoan,
  customerId
}) => {
  const [charges, setCharges] = useState<Charge[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [dialogOpen, setDialogOpen] = useState(false);

  const [formData, setFormData] = useState({
    chargeType: 'PROCESSING',
    amount: '',
    chargeDate: new Date().toISOString().split('T')[0],
    dueDate: '',
    isUpfront: true,
    description: ''
  });

  useEffect(() => {
    if (selectedLoan) {
      fetchCharges();
    }
  }, [selectedLoan]);

  const fetchCharges = async () => {
    if (!selectedLoan) return;

    setLoading(true);
    setError(null);

    try {
      const response = await fetch(`/api/v2/loan/${selectedLoan.loanId}/charges`);
      if (!response.ok) {
        throw new Error('Failed to fetch charges');
      }

      const data = await response.json();
      setCharges(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to fetch charges');
      setCharges([]);
    } finally {
      setLoading(false);
    }
  };

  const handleInputChange = (field: string, value: string | boolean) => {
    setFormData(prev => ({
      ...prev,
      [field]: value
    }));
  };

  const validateForm = () => {
    if (!formData.amount || parseFloat(formData.amount) <= 0) {
      setError('Please enter a valid charge amount');
      return false;
    }
    if (!formData.chargeDate) {
      setError('Please select a charge date');
      return false;
    }
    return true;
  };

  const handleSubmit = async () => {
    if (!validateForm()) return;

    // Use customer ID from selected loan if available, otherwise use the passed customerId
    const effectiveCustomerId = selectedLoan?.customerId || customerId;
    
    if (!effectiveCustomerId) {
      setError('No customer selected. Please select a loan first.');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const chargeData = {
        chargeType: formData.chargeType,
        amount: parseFloat(formData.amount),
        appliedOnDate: formData.chargeDate,
        dueDate: formData.dueDate || undefined,
        isUpfront: formData.isUpfront,
        remarks: formData.description || `${formData.chargeType.replace('_', ' ')} charge`,
        createdBy: 'LMS_USER'
      };

      const response = await fetch(`/api/v2/loan/${selectedLoan.loanId}/charge`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(chargeData)
      });

      if (!response.ok) {
        const errorData = await response.text();
        throw new Error(errorData || 'Failed to add charge');
      }

      setSuccess('Charge added successfully!');
      setDialogOpen(false);
      
      // Reset form
      setFormData({
        chargeType: 'PROCESSING',
        amount: '',
        chargeDate: new Date().toISOString().split('T')[0],
        dueDate: '',
        isUpfront: true,
        description: ''
      });

      // Refresh charges list
      fetchCharges();

    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to add charge');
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

  const getStatusColor = (status: string) => {
    switch (status.toLowerCase()) {
      case 'paid': case 'collected': return 'success';
      case 'pending': case 'due': return 'warning';
      case 'overdue': case 'failed': return 'error';
      case 'waived': return 'info';
      default: return 'default';
    }
  };

  const totalCharges = charges.reduce((sum, charge) => sum + charge.amount, 0);
  const totalPaid = charges.reduce((sum, charge) => sum + (charge.paidAmount || 0), 0);
  const totalOutstanding = totalCharges - totalPaid;

  return (
    <Box>
      <Typography variant="h4" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
        <Receipt />
        Charges Management
      </Typography>

      {/* Loan Summary */}
      {selectedLoan && (
        <Card sx={{ mb: 3 }}>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Loan: {selectedLoan.loanId}
            </Typography>
            <Grid container spacing={2}>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Total Charges</Typography>
                <Typography variant="h6">{formatCurrency(totalCharges)}</Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Total Paid</Typography>
                <Typography variant="h6" color="success.main">{formatCurrency(totalPaid)}</Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Outstanding</Typography>
                <Typography variant="h6" color={totalOutstanding > 0 ? "error.main" : "success.main"}>
                  {formatCurrency(totalOutstanding)}
                </Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Number of Charges</Typography>
                <Typography variant="h6">{charges.length}</Typography>
              </Grid>
            </Grid>
          </CardContent>
        </Card>
      )}

      {/* Error/Success Alerts */}
      {error && (
        <Alert severity="error" sx={{ mb: 3 }} onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      {success && (
        <Alert severity="success" sx={{ mb: 3 }} onClose={() => setSuccess(null)}>
          {success}
        </Alert>
      )}

      {/* Actions */}
      <Box sx={{ mb: 3, display: 'flex', gap: 2 }}>
        <Button
          variant="contained"
          startIcon={<Add />}
          onClick={() => {
            if (!selectedLoan) {
              setError('Please select a loan first to add charges.');
              return;
            }
            setDialogOpen(true);
          }}
          disabled={!selectedLoan}
        >
          Add Charge
        </Button>
        <Button
          variant="outlined"
          startIcon={<Refresh />}
          onClick={fetchCharges}
          disabled={!selectedLoan || loading}
        >
          Refresh
        </Button>
      </Box>

      {/* Charges Table */}
      <Card>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Charges History ({charges.length})
          </Typography>
          
          {loading ? (
            <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
              <CircularProgress />
            </Box>
          ) : charges.length > 0 ? (
            <TableContainer component={Paper} variant="outlined">
              <Table>
                <TableHead>
                  <TableRow>
                    <TableCell>Charge Type</TableCell>
                    <TableCell>Amount</TableCell>
                    <TableCell>Charge Date</TableCell>
                    <TableCell>Due Date</TableCell>
                    <TableCell>Paid Amount</TableCell>
                    <TableCell>Outstanding</TableCell>
                    <TableCell>Status</TableCell>
                    <TableCell>Description</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {charges.map((charge) => (
                    <TableRow key={charge.chargeId}>
                      <TableCell>
                        <Box>
                          <Typography variant="body2" fontWeight="bold">
                            {charge.chargeType.replace('_', ' ')}
                          </Typography>
                          {charge.isUpfront && (
                            <Chip label="Upfront" size="small" variant="outlined" />
                          )}
                        </Box>
                      </TableCell>
                      <TableCell>
                        <Typography variant="body2" fontWeight="bold">
                          {formatCurrency(charge.amount)}
                        </Typography>
                      </TableCell>
                      <TableCell>
                        {new Date(charge.appliedOnDate).toLocaleDateString()}
                      </TableCell>
                      <TableCell>
                        {charge.dueDate ? 
                          new Date(charge.dueDate).toLocaleDateString() : 
                          'N/A'
                        }
                      </TableCell>
                      <TableCell>{formatCurrency(charge.paidAmount || 0)}</TableCell>
                      <TableCell>
                        <Typography 
                          variant="body2" 
                          color={charge.amount - (charge.paidAmount || 0) > 0 ? "error.main" : "success.main"}
                          fontWeight="bold"
                        >
                          {formatCurrency(charge.amount - (charge.paidAmount || 0))}
                        </Typography>
                      </TableCell>
                      <TableCell>
                        <Chip 
                          label={charge.status || 'PENDING'} 
                          color={getStatusColor(charge.status || 'PENDING') as any} 
                          size="small" 
                        />
                      </TableCell>
                      <TableCell>
                        <Typography variant="body2" color="text.secondary">
                          {charge.remarks || '-'}
                        </Typography>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          ) : (
            <Box sx={{ textAlign: 'center', py: 4 }}>
              <Receipt sx={{ fontSize: 64, color: 'text.secondary', mb: 2 }} />
              <Typography variant="h6" gutterBottom>
                No Charges Applied
              </Typography>
              <Typography color="text.secondary">
                Add charges like processing fees, insurance, or other loan-related costs.
              </Typography>
            </Box>
          )}
        </CardContent>
      </Card>

      {/* Add Charge Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Add New Charge</DialogTitle>
        <DialogContent>
          <Grid container spacing={2} sx={{ mt: 1 }}>
            <Grid item xs={12}>
              <FormControl fullWidth>
                <InputLabel>Charge Type</InputLabel>
                <Select
                  value={formData.chargeType}
                  onChange={(e) => handleInputChange('chargeType', e.target.value)}
                >
                  <MenuItem value="PROCESSING">Processing Fee</MenuItem>
                  <MenuItem value="DOCUMENTATION">Documentation Charge</MenuItem>
                  <MenuItem value="INSURANCE">Insurance Premium</MenuItem>
                  <MenuItem value="PENALTY">Late Payment Fee</MenuItem>
                  <MenuItem value="PREPAYMENT">Prepayment Penalty</MenuItem>
                  <MenuItem value="LEGAL">Legal Charge</MenuItem>
                  <MenuItem value="VALUATION">Valuation Charge</MenuItem>
                  <MenuItem value="FORECLOSURE">Foreclosure Charge</MenuItem>
                </Select>
              </FormControl>
            </Grid>

            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Charge Amount (₹)"
                type="number"
                value={formData.amount}
                onChange={(e) => handleInputChange('amount', e.target.value)}
                inputProps={{ min: 1, step: 100 }}
                required
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                fullWidth
                label="Charge Date"
                type="date"
                value={formData.chargeDate}
                onChange={(e) => handleInputChange('chargeDate', e.target.value)}
                InputLabelProps={{ shrink: true }}
                required
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                fullWidth
                label="Due Date"
                type="date"
                value={formData.dueDate}
                onChange={(e) => handleInputChange('dueDate', e.target.value)}
                InputLabelProps={{ shrink: true }}
                helperText="Optional"
              />
            </Grid>

            <Grid item xs={12}>
              <FormControlLabel
                control={
                  <Switch
                    checked={formData.isUpfront}
                    onChange={(e) => handleInputChange('isUpfront', e.target.checked)}
                  />
                }
                label="Upfront Charge (Collected immediately)"
              />
            </Grid>

            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Description"
                multiline
                rows={2}
                value={formData.description}
                onChange={(e) => handleInputChange('description', e.target.value)}
                placeholder="Optional - Charge details or purpose"
              />
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Cancel</Button>
          <Button 
            onClick={handleSubmit} 
            variant="contained"
            disabled={loading}
          >
            {loading ? 'Processing...' : 'Add Charge'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default ChargesScreen;

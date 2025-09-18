import React, { useState, useEffect } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Grid,
  Button,
  TextField,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Chip,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Alert,
  Tabs,
  Tab,
  Divider
} from '@mui/material';
import {
  Add,
  AccountBalance,
  TrendingUp,
  Receipt,
  Description
} from '@mui/icons-material';

interface LoanDetails {
  loanId: string;
  customerId: string;
  sanctionAmount: number;
  totalDisbursed: number;
  outstandingPrincipal: number;
  status: string;
  loanType: string;
  sanctionedDate: string;
  maturityDate: string;
  currentRate: number;
}

interface Disbursement {
  disbursementId: string;
  amount: number;
  disbursementDate: string;
  mode: string;
  cumulativeBalance: number;
  status: string;
}

interface RatePhase {
  ratePhaseId: string;
  effectiveDate: string;
  endDate?: string;
  annualRate: number;
  compoundingFrequency: string;
  isActive: boolean;
}

interface Charge {
  chargeId: string;
  chargeType: string;
  amount: number;
  chargeDate: string;
  dueDate?: string;
  paidAmount: number;
  status: string;
  description?: string;
}

interface EventHistory {
  eventId: string;
  eventType: string;
  eventDate: string;
  description: string;
  oldValues?: any;
  newValues?: any;
  createdBy: string;
}

interface LoanManagementProps {
  loanId: string;
  customerId: string;
}

const LoanManagement: React.FC<LoanManagementProps> = ({ loanId, customerId }) => {
  const [loanDetails, setLoanDetails] = useState<LoanDetails | null>(null);
  const [disbursements, setDisbursements] = useState<Disbursement[]>([]);
  const [ratePhases, setRatePhases] = useState<RatePhase[]>([]);
  const [charges, setCharges] = useState<Charge[]>([]);
  const [eventHistory, setEventHistory] = useState<EventHistory[]>([]);
  const [activeTab, setActiveTab] = useState(0);
  const [, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Dialog states
  const [disbursementDialog, setDisbursementDialog] = useState(false);
  const [rateChangeDialog, setRateChangeDialog] = useState(false);
  const [chargeDialog, setChargeDialog] = useState(false);
  const [kfsDialog, setKfsDialog] = useState(false);

  // Form states
  const [disbursementForm, setDisbursementForm] = useState({
    amount: '',
    disbursementDate: '',
    mode: 'NEFT'
  });

  const [rateChangeForm, setRateChangeForm] = useState({
    effectiveDate: '',
    annualRate: '',
    compoundingFrequency: 'MONTHLY'
  });

  const [chargeForm, setChargeForm] = useState({
    chargeType: 'PROCESSING_FEE',
    amount: '',
    chargeDate: '',
    dueDate: '',
    description: ''
  });

  const [kfsData, setKfsData] = useState<any>(null);

  const fetchLoanData = React.useCallback(async () => {
    setLoading(true);
    setError(null);

    try {
      // Fetch loan details
      const loanResponse = await fetch(`/api/v2/loan/${loanId}`);
      if (!loanResponse.ok) throw new Error('Failed to fetch loan details');
      const loan = await loanResponse.json();
      setLoanDetails(loan);

      // Fetch disbursements
      const disbursementResponse = await fetch(`/api/v2/loan/${loanId}/disbursements`);
      if (disbursementResponse.ok) {
        const disbursementData = await disbursementResponse.json();
        setDisbursements(disbursementData);
      }

      // Fetch rate phases
      const rateResponse = await fetch(`/api/v2/loan/${loanId}/rate-phases`);
      if (rateResponse.ok) {
        const rateData = await rateResponse.json();
        setRatePhases(rateData);
      }

      // Fetch charges
      const chargeResponse = await fetch(`/api/v2/loan/${loanId}/charges`);
      if (chargeResponse.ok) {
        const chargeData = await chargeResponse.json();
        setCharges(chargeData);
      }

      // Fetch event history
      const historyResponse = await fetch(`/api/v2/loan/${loanId}/history`);
      if (historyResponse.ok) {
        const historyData = await historyResponse.json();
        setEventHistory(historyData);
      }

    } catch (err) {
      setError('Failed to fetch loan data');
      console.error('Fetch error:', err);
    } finally {
      setLoading(false);
    }
  }, [loanId]);

  useEffect(() => {
    if (loanId) {
      fetchLoanData();
    }
  }, [loanId, fetchLoanData]);

  const handleAddDisbursement = async () => {
    try {
      const response = await fetch(`/api/v2/customer/${customerId}/disbursement`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(disbursementForm)
      });

      if (!response.ok) throw new Error('Failed to add disbursement');
      
      setDisbursementDialog(false);
      setDisbursementForm({ amount: '', disbursementDate: '', mode: 'NEFT' });
      fetchLoanData();
    } catch (err) {
      setError('Failed to add disbursement');
      console.error('Disbursement error:', err);
    }
  };

  const handleRateChange = async () => {
    try {
      const response = await fetch(`/api/v2/customer/${customerId}/rate-change`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(rateChangeForm)
      });

      if (!response.ok) throw new Error('Failed to change rate');
      
      setRateChangeDialog(false);
      setRateChangeForm({ effectiveDate: '', annualRate: '', compoundingFrequency: 'MONTHLY' });
      fetchLoanData();
    } catch (err) {
      setError('Failed to change rate');
      console.error('Rate change error:', err);
    }
  };

  const handleAddCharge = async () => {
    try {
      const response = await fetch(`/api/v2/customer/${customerId}/charge`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(chargeForm)
      });

      if (!response.ok) throw new Error('Failed to add charge');
      
      setChargeDialog(false);
      setChargeForm({ chargeType: 'PROCESSING_FEE', amount: '', chargeDate: '', dueDate: '', description: '' });
      fetchLoanData();
    } catch (err) {
      setError('Failed to add charge');
      console.error('Charge error:', err);
    }
  };

  const generateKFS = async () => {
    try {
      const response = await fetch(`/api/v2/loan/${loanId}/kfs`);
      if (!response.ok) throw new Error('Failed to generate KFS');
      
      const kfs = await response.json();
      setKfsData(kfs);
      setKfsDialog(true);
    } catch (err) {
      setError('Failed to generate KFS');
      console.error('KFS error:', err);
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
      case 'active': case 'completed': case 'paid': return 'success';
      case 'pending': case 'scheduled': return 'warning';
      case 'failed': case 'overdue': return 'error';
      default: return 'default';
    }
  };

  if (!loanDetails) {
    return (
      <Box sx={{ p: 3 }}>
        <Typography>Loading loan details...</Typography>
      </Box>
    );
  }

  return (
    <Box sx={{ p: 3 }}>
      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      {/* Loan Summary Card */}
      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Grid container spacing={3}>
            <Grid item xs={12} md={8}>
              <Typography variant="h5" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                <AccountBalance />
                Loan {loanDetails.loanId}
                <Chip label={loanDetails.status} color={getStatusColor(loanDetails.status) as any} />
                <Chip label={loanDetails.loanType} variant="outlined" />
              </Typography>
              
              <Grid container spacing={2}>
                <Grid item xs={6} sm={3}>
                  <Typography variant="caption" display="block">Sanctioned Amount</Typography>
                  <Typography variant="h6">{formatCurrency(loanDetails.sanctionAmount)}</Typography>
                </Grid>
                <Grid item xs={6} sm={3}>
                  <Typography variant="caption" display="block">Total Disbursed</Typography>
                  <Typography variant="h6">{formatCurrency(loanDetails.totalDisbursed)}</Typography>
                </Grid>
                <Grid item xs={6} sm={3}>
                  <Typography variant="caption" display="block">Outstanding</Typography>
                  <Typography variant="h6">{formatCurrency(loanDetails.outstandingPrincipal)}</Typography>
                </Grid>
                <Grid item xs={6} sm={3}>
                  <Typography variant="caption" display="block">Current Rate</Typography>
                  <Typography variant="h6">{loanDetails.currentRate}%</Typography>
                </Grid>
              </Grid>
            </Grid>
            
            <Grid item xs={12} md={4}>
              <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1 }}>
                <Button
                  variant="contained"
                  startIcon={<Add />}
                  onClick={() => setDisbursementDialog(true)}
                  fullWidth
                >
                  Add Disbursement
                </Button>
                <Button
                  variant="outlined"
                  startIcon={<TrendingUp />}
                  onClick={() => setRateChangeDialog(true)}
                  fullWidth
                >
                  Change Rate
                </Button>
                <Button
                  variant="outlined"
                  startIcon={<Receipt />}
                  onClick={() => setChargeDialog(true)}
                  fullWidth
                >
                  Add Charge
                </Button>
                <Button
                  variant="outlined"
                  startIcon={<Description />}
                  onClick={generateKFS}
                  fullWidth
                >
                  Generate KFS
                </Button>
              </Box>
            </Grid>
          </Grid>
        </CardContent>
      </Card>

      {/* Tabs for different sections */}
      <Card>
        <Tabs value={activeTab} onChange={(e, newValue) => setActiveTab(newValue)}>
          <Tab label="Disbursements" />
          <Tab label="Rate Phases" />
          <Tab label="Charges" />
          <Tab label="Event History" />
        </Tabs>

        <CardContent>
          {/* Disbursements Tab */}
          {activeTab === 0 && (
            <TableContainer component={Paper} variant="outlined">
              <Table>
                <TableHead>
                  <TableRow>
                    <TableCell>Date</TableCell>
                    <TableCell>Amount</TableCell>
                    <TableCell>Mode</TableCell>
                    <TableCell>Cumulative</TableCell>
                    <TableCell>Status</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {disbursements.map((disbursement) => (
                    <TableRow key={disbursement.disbursementId}>
                      <TableCell>{new Date(disbursement.disbursementDate).toLocaleDateString()}</TableCell>
                      <TableCell>{formatCurrency(disbursement.amount)}</TableCell>
                      <TableCell>{disbursement.mode}</TableCell>
                      <TableCell>{formatCurrency(disbursement.cumulativeBalance)}</TableCell>
                      <TableCell>
                        <Chip label={disbursement.status} color={getStatusColor(disbursement.status) as any} size="small" />
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}

          {/* Rate Phases Tab */}
          {activeTab === 1 && (
            <TableContainer component={Paper} variant="outlined">
              <Table>
                <TableHead>
                  <TableRow>
                    <TableCell>Effective Date</TableCell>
                    <TableCell>End Date</TableCell>
                    <TableCell>Annual Rate</TableCell>
                    <TableCell>Compounding</TableCell>
                    <TableCell>Status</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {ratePhases.map((phase) => (
                    <TableRow key={phase.ratePhaseId}>
                      <TableCell>{new Date(phase.effectiveDate).toLocaleDateString()}</TableCell>
                      <TableCell>{phase.endDate ? new Date(phase.endDate).toLocaleDateString() : 'Current'}</TableCell>
                      <TableCell>{phase.annualRate}%</TableCell>
                      <TableCell>{phase.compoundingFrequency}</TableCell>
                      <TableCell>
                        <Chip 
                          label={phase.isActive ? 'Active' : 'Closed'} 
                          color={phase.isActive ? 'success' : 'default'} 
                          size="small" 
                        />
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}

          {/* Charges Tab */}
          {activeTab === 2 && (
            <TableContainer component={Paper} variant="outlined">
              <Table>
                <TableHead>
                  <TableRow>
                    <TableCell>Type</TableCell>
                    <TableCell>Amount</TableCell>
                    <TableCell>Charge Date</TableCell>
                    <TableCell>Due Date</TableCell>
                    <TableCell>Paid</TableCell>
                    <TableCell>Status</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {charges.map((charge) => (
                    <TableRow key={charge.chargeId}>
                      <TableCell>{charge.chargeType}</TableCell>
                      <TableCell>{formatCurrency(charge.amount)}</TableCell>
                      <TableCell>{new Date(charge.chargeDate).toLocaleDateString()}</TableCell>
                      <TableCell>{charge.dueDate ? new Date(charge.dueDate).toLocaleDateString() : '-'}</TableCell>
                      <TableCell>{formatCurrency(charge.paidAmount)}</TableCell>
                      <TableCell>
                        <Chip label={charge.status} color={getStatusColor(charge.status) as any} size="small" />
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}

          {/* Event History Tab */}
          {activeTab === 3 && (
            <TableContainer component={Paper} variant="outlined">
              <Table>
                <TableHead>
                  <TableRow>
                    <TableCell>Date</TableCell>
                    <TableCell>Event Type</TableCell>
                    <TableCell>Description</TableCell>
                    <TableCell>Created By</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {eventHistory.map((event) => (
                    <TableRow key={event.eventId}>
                      <TableCell>{new Date(event.eventDate).toLocaleString()}</TableCell>
                      <TableCell>
                        <Chip label={event.eventType} variant="outlined" size="small" />
                      </TableCell>
                      <TableCell>{event.description}</TableCell>
                      <TableCell>{event.createdBy}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}
        </CardContent>
      </Card>

      {/* Disbursement Dialog */}
      <Dialog open={disbursementDialog} onClose={() => setDisbursementDialog(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Add Disbursement</DialogTitle>
        <DialogContent>
          <Grid container spacing={2} sx={{ mt: 1 }}>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Amount"
                type="number"
                value={disbursementForm.amount}
                onChange={(e) => setDisbursementForm({ ...disbursementForm, amount: e.target.value })}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Disbursement Date"
                type="date"
                value={disbursementForm.disbursementDate}
                onChange={(e) => setDisbursementForm({ ...disbursementForm, disbursementDate: e.target.value })}
                InputLabelProps={{ shrink: true }}
              />
            </Grid>
            <Grid item xs={12}>
              <FormControl fullWidth>
                <InputLabel>Mode</InputLabel>
                <Select
                  value={disbursementForm.mode}
                  onChange={(e) => setDisbursementForm({ ...disbursementForm, mode: e.target.value })}
                >
                  <MenuItem value="NEFT">NEFT</MenuItem>
                  <MenuItem value="RTGS">RTGS</MenuItem>
                  <MenuItem value="CHEQUE">Cheque</MenuItem>
                  <MenuItem value="CASH">Cash</MenuItem>
                </Select>
              </FormControl>
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDisbursementDialog(false)}>Cancel</Button>
          <Button onClick={handleAddDisbursement} variant="contained">Add Disbursement</Button>
        </DialogActions>
      </Dialog>

      {/* Rate Change Dialog */}
      <Dialog open={rateChangeDialog} onClose={() => setRateChangeDialog(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Change Interest Rate</DialogTitle>
        <DialogContent>
          <Grid container spacing={2} sx={{ mt: 1 }}>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Effective Date"
                type="date"
                value={rateChangeForm.effectiveDate}
                onChange={(e) => setRateChangeForm({ ...rateChangeForm, effectiveDate: e.target.value })}
                InputLabelProps={{ shrink: true }}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Annual Rate (%)"
                type="number"
                inputProps={{ step: 0.01 }}
                value={rateChangeForm.annualRate}
                onChange={(e) => setRateChangeForm({ ...rateChangeForm, annualRate: e.target.value })}
              />
            </Grid>
            <Grid item xs={12}>
              <FormControl fullWidth>
                <InputLabel>Compounding Frequency</InputLabel>
                <Select
                  value={rateChangeForm.compoundingFrequency}
                  onChange={(e) => setRateChangeForm({ ...rateChangeForm, compoundingFrequency: e.target.value })}
                >
                  <MenuItem value="MONTHLY">Monthly</MenuItem>
                  <MenuItem value="QUARTERLY">Quarterly</MenuItem>
                  <MenuItem value="HALF_YEARLY">Half Yearly</MenuItem>
                  <MenuItem value="YEARLY">Yearly</MenuItem>
                </Select>
              </FormControl>
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setRateChangeDialog(false)}>Cancel</Button>
          <Button onClick={handleRateChange} variant="contained">Change Rate</Button>
        </DialogActions>
      </Dialog>

      {/* Charge Dialog */}
      <Dialog open={chargeDialog} onClose={() => setChargeDialog(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Add Charge</DialogTitle>
        <DialogContent>
          <Grid container spacing={2} sx={{ mt: 1 }}>
            <Grid item xs={12}>
              <FormControl fullWidth>
                <InputLabel>Charge Type</InputLabel>
                <Select
                  value={chargeForm.chargeType}
                  onChange={(e) => setChargeForm({ ...chargeForm, chargeType: e.target.value })}
                >
                  <MenuItem value="PROCESSING_FEE">Processing Fee</MenuItem>
                  <MenuItem value="LATE_PAYMENT_FEE">Late Payment Fee</MenuItem>
                  <MenuItem value="PREPAYMENT_PENALTY">Prepayment Penalty</MenuItem>
                  <MenuItem value="DOCUMENTATION_CHARGE">Documentation Charge</MenuItem>
                  <MenuItem value="OTHER">Other</MenuItem>
                </Select>
              </FormControl>
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Amount"
                type="number"
                value={chargeForm.amount}
                onChange={(e) => setChargeForm({ ...chargeForm, amount: e.target.value })}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Charge Date"
                type="date"
                value={chargeForm.chargeDate}
                onChange={(e) => setChargeForm({ ...chargeForm, chargeDate: e.target.value })}
                InputLabelProps={{ shrink: true }}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Due Date (Optional)"
                type="date"
                value={chargeForm.dueDate}
                onChange={(e) => setChargeForm({ ...chargeForm, dueDate: e.target.value })}
                InputLabelProps={{ shrink: true }}
              />
            </Grid>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Description"
                multiline
                rows={2}
                value={chargeForm.description}
                onChange={(e) => setChargeForm({ ...chargeForm, description: e.target.value })}
              />
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setChargeDialog(false)}>Cancel</Button>
          <Button onClick={handleAddCharge} variant="contained">Add Charge</Button>
        </DialogActions>
      </Dialog>

      {/* KFS Dialog */}
      <Dialog open={kfsDialog} onClose={() => setKfsDialog(false)} maxWidth="md" fullWidth>
        <DialogTitle>Key Fact Sheet</DialogTitle>
        <DialogContent>
          {kfsData && (
            <Box sx={{ mt: 2 }}>
              <Typography variant="h6" gutterBottom>Loan Summary</Typography>
              <Grid container spacing={2}>
                <Grid item xs={6}>
                  <Typography variant="body2">Loan ID: {kfsData.loanId}</Typography>
                  <Typography variant="body2">Customer: {kfsData.customerName}</Typography>
                  <Typography variant="body2">Sanctioned Amount: {formatCurrency(kfsData.sanctionAmount)}</Typography>
                </Grid>
                <Grid item xs={6}>
                  <Typography variant="body2">Current EMI: {formatCurrency(kfsData.currentEMI)}</Typography>
                  <Typography variant="body2">Total Interest: {formatCurrency(kfsData.totalInterest)}</Typography>
                  <Typography variant="body2">Total Cost: {formatCurrency(kfsData.totalCost)}</Typography>
                </Grid>
              </Grid>
              
              <Divider sx={{ my: 2 }} />
              
              <Typography variant="h6" gutterBottom>Rate History</Typography>
              {kfsData.ratePhases?.map((phase: any, index: number) => (
                <Typography key={index} variant="body2">
                  {new Date(phase.effectiveDate).toLocaleDateString()} - {phase.endDate ? new Date(phase.endDate).toLocaleDateString() : 'Current'}: {phase.annualRate}%
                </Typography>
              ))}
              
              <Divider sx={{ my: 2 }} />
              
              <Typography variant="h6" gutterBottom>Disbursement History</Typography>
              {kfsData.disbursements?.map((disbursement: any, index: number) => (
                <Typography key={index} variant="body2">
                  {new Date(disbursement.disbursementDate).toLocaleDateString()}: {formatCurrency(disbursement.amount)}
                </Typography>
              ))}
            </Box>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setKfsDialog(false)}>Close</Button>
          <Button variant="contained">Download PDF</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default LoanManagement;

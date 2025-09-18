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
  Divider,
  IconButton,
  Tooltip,
  Switch,
  FormControlLabel
} from '@mui/material';
import { 
  AccountBalanceWallet, 
  Add, 
  Refresh, 
  Edit, 
  Save, 
  Cancel, 
  Lock,
  LockOpen,
  History
} from '@mui/icons-material';

interface Disbursement {
  disbursementId: string;
  amount: number;
  disbursementDate: string;
  mode: string;
  cumulativeBalance: number;
  status: string;
  beneficiaryAccount?: string;
  description?: string;
  isActual: boolean;
  createdAt?: string;
  updatedAt?: string;
}

interface EditableDisbursement extends Disbursement {
  isEditing?: boolean;
  originalAmount?: number;
  originalDate?: string;
}

interface DisbursementScreenProps {
  selectedLoan: any;
  onLoanSelect: (loan: any) => void;
  customerId: string;
}

const DisbursementScreen: React.FC<DisbursementScreenProps> = ({
  selectedLoan,
  customerId
}) => {
  const [disbursements, setDisbursements] = useState<EditableDisbursement[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [kfsRegenerating, setKfsRegenerating] = useState(false);
  const [hasUnsavedChanges, setHasUnsavedChanges] = useState(false);
  const [summaryData, setSummaryData] = useState({
    sanctionAmount: 0,
    totalActualDisbursed: 0,
    totalFuturePlanned: 0,
    remainingAmount: 0
  });

  const [formData, setFormData] = useState({
    amount: '',
    disbursementDate: new Date().toISOString().split('T')[0],
    mode: 'NEFT',
    beneficiaryAccount: '',
    description: ''
  });

  useEffect(() => {
    if (selectedLoan) {
      fetchDisbursements();
    }
  }, [selectedLoan]);

  const fetchDisbursements = async () => {
    if (!selectedLoan) return;

    setLoading(true);
    setError(null);

    try {
      // Use the correct disbursement-schedule endpoint instead of KFS
      const scheduleResponse = await fetch(`/api/v2/loan/${selectedLoan.loanId}/disbursement-schedule`);
      if (!scheduleResponse.ok) {
        throw new Error(`Failed to fetch disbursement schedule: ${scheduleResponse.status} ${scheduleResponse.statusText}`);
      }

      const scheduleData = await scheduleResponse.json();
      console.log('Disbursement Schedule Data received:', scheduleData);

      // Map actual disbursements with correct field names
      const actualDisbursements = (scheduleData.actualDisbursements || []).map((d: any) => ({
        disbursementId: d.disbursementId.toString(),
        amount: d.disbursedAmount || d.amount,
        disbursementDate: d.disbursementDate,
        mode: d.mode || 'NEFT',
        cumulativeBalance: d.cumulativeBalance || 0,
        status: 'DISBURSED',
        isActual: true,
        description: d.description || d.remarks || 'Actual disbursement'
      }));

      // Map future disbursements with correct field names
      const plannedDisbursements = (scheduleData.futureDisbursements || []).map((d: any) => ({
        disbursementId: d.disbursementId.toString(),
        amount: d.disbursedAmount || d.amount,
        disbursementDate: d.disbursementDate,
        mode: d.mode || 'NEFT',
        cumulativeBalance: 0,
        status: 'PLANNED',
        isActual: false,
        description: d.description || d.remarks || 'Planned disbursement'
      }));

      console.log('Actual disbursements:', actualDisbursements);
      console.log('Planned disbursements:', plannedDisbursements);

      // Store summary data for validation
      setSummaryData({
        sanctionAmount: scheduleData.summary?.sanctionAmount || 0,
        totalActualDisbursed: scheduleData.summary?.totalActualDisbursed || 0,
        totalFuturePlanned: scheduleData.summary?.totalFuturePlanned || 0,
        remainingAmount: scheduleData.summary?.remainingAmount || 0
      });

      // Combine and add editing properties
      const allDisbursements = [...actualDisbursements, ...plannedDisbursements];
      const disbursementsWithEditing = allDisbursements.map((d: Disbursement) => ({
        ...d,
        isEditing: false,
        originalAmount: d.amount,
        originalDate: d.disbursementDate
      }));

      setDisbursements(disbursementsWithEditing);
      setHasUnsavedChanges(false);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to fetch disbursements');
      setDisbursements([]);
    } finally {
      setLoading(false);
    }
  };

  const handleInputChange = (field: string, value: string) => {
    setFormData(prev => ({
      ...prev,
      [field]: value
    }));
  };

  const validateForm = () => {
    if (!formData.amount || parseFloat(formData.amount) <= 0) {
      setError('Please enter a valid disbursement amount');
      return false;
    }
    if (!formData.disbursementDate) {
      setError('Please select a disbursement date');
      return false;
    }
    return true;
  };

  const handleAddDisbursement = async () => {
    if (!validateForm()) return;

    setLoading(true);
    setError(null);

    try {
      const disbursementData = {
        disbursedAmount: parseFloat(formData.amount),
        disbursementDate: formData.disbursementDate,
        mode: formData.mode,
        beneficiaryAccount: formData.beneficiaryAccount || null,
        remarks: formData.description || `Disbursement via ${formData.mode}`,
        createdBy: "LMS_USER",
        isActual: true // Mark as actual disbursement
      };

      const response = await fetch(`/api/v2/loan/${selectedLoan.loanId}/disbursement`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(disbursementData)
      });

      if (!response.ok) {
        const errorData = await response.text();
        throw new Error(errorData || 'Failed to add disbursement');
      }

      setSuccess('Disbursement added successfully!');
      setDialogOpen(false);
      
      // Reset form
      setFormData({
        amount: '',
        disbursementDate: new Date().toISOString().split('T')[0],
        mode: 'NEFT',
        beneficiaryAccount: '',
        description: ''
      });

      // Refresh disbursements list
      await fetchDisbursements();
      
      // Trigger KFS regeneration
      await triggerKfsRegeneration('DISBURSEMENT_CHANGE');

    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to add disbursement');
    } finally {
      setLoading(false);
    }
  };

  const triggerKfsRegeneration = async (triggerType: string) => {
    if (!selectedLoan) return;
    
    setKfsRegenerating(true);
    try {
      const response = await fetch(`/api/v2/loan/${selectedLoan.loanId}/kfs`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        }
      });
      
      if (response.ok) {
        setSuccess(prev => prev + ' KFS regenerated successfully.');
      }
    } catch (err) {
      console.warn('KFS regeneration failed:', err);
    } finally {
      setKfsRegenerating(false);
    }
  };

  const handleEditDisbursement = (disbursementId: string) => {
    setDisbursements(prev => prev.map(d => 
      d.disbursementId === disbursementId 
        ? { ...d, isEditing: true }
        : { ...d, isEditing: false }
    ));
  };

  const handleCancelEdit = (disbursementId: string) => {
    setDisbursements(prev => prev.map(d => 
      d.disbursementId === disbursementId 
        ? { 
            ...d, 
            isEditing: false,
            amount: d.originalAmount || d.amount,
            disbursementDate: d.originalDate || d.disbursementDate
          }
        : d
    ));
    setHasUnsavedChanges(false);
  };

  const handleSaveEdit = async (disbursementId: string) => {
    const disbursement = disbursements.find(d => d.disbursementId === disbursementId);
    if (!disbursement) return;

    setLoading(true);
    try {
      // Get all current future disbursements and update the edited one
      const futureDisbursements = disbursements
        .filter(d => !d.isActual)
        .map(d => ({
          disbursedAmount: d.disbursementId === disbursementId ? disbursement.amount : d.amount,
          disbursementDate: d.disbursementId === disbursementId ? disbursement.disbursementDate : d.disbursementDate,
          mode: d.disbursementId === disbursementId ? disbursement.mode : d.mode,
          beneficiaryAccount: d.disbursementId === disbursementId ? disbursement.beneficiaryAccount : d.beneficiaryAccount,
          remarks: d.disbursementId === disbursementId ? disbursement.description : d.description
        }));

      const updateData = {
        futureDisbursements: futureDisbursements,
        updatedBy: "LMS_USER"
      };

      const response = await fetch(`/api/v2/loan/${selectedLoan.loanId}/disbursement-schedule`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(updateData)
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`Failed to update disbursement: ${errorText}`);
      }

      // Refresh the entire disbursement schedule after successful update
      await fetchDisbursements();
      
      setSuccess('Disbursement updated successfully!');
      setHasUnsavedChanges(false);
      
      // Trigger KFS regeneration for future disbursement changes
      if (!disbursement.isActual) {
        await triggerKfsRegeneration('DISBURSEMENT_CHANGE');
      }
      
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to update disbursement');
    } finally {
      setLoading(false);
    }
  };

  const handleDisbursementFieldChange = (disbursementId: string, field: string, value: any) => {
    setDisbursements(prev => prev.map(d => 
      d.disbursementId === disbursementId 
        ? { ...d, [field]: value }
        : d
    ));
    setHasUnsavedChanges(true);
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
    if (!status) return 'default';
    switch (status.toLowerCase()) {
      case 'completed': case 'success': return 'success';
      case 'pending': case 'processing': return 'warning';
      case 'failed': case 'rejected': return 'error';
      default: return 'default';
    }
  };

  // Separate disbursements 
  const actualDisbursements = disbursements.filter(d => d.isActual);
  const plannedDisbursements = disbursements.filter(d => !d.isActual);
  
  // Use backend summary data for accurate calculations
  const totalActualDisbursed = summaryData.totalActualDisbursed;
  const totalPlannedDisbursed = summaryData.totalFuturePlanned;
  // Total disbursed should only include ACTUAL disbursements, not planned ones
  const totalDisbursed = totalActualDisbursed;
  const pendingAmount = summaryData.remainingAmount;
  const sanctionAmount = summaryData.sanctionAmount || selectedLoan?.sanctionAmount || 0;

  const validateTotalAmount = () => {
    return totalDisbursed <= sanctionAmount;
  };

  return (
    <Box>
      <Typography variant="h4" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
        <AccountBalanceWallet />
        Disbursements
      </Typography>

      {/* Loan Summary */}
      {selectedLoan && (
        <Card sx={{ mb: 3 }}>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Loan: {selectedLoan.loanId}
            </Typography>
            <Grid container spacing={2}>
              <Grid item xs={6} md={2}>
                <Typography variant="body2" color="text.secondary">Sanctioned Amount</Typography>
                <Typography variant="h6">{formatCurrency(sanctionAmount)}</Typography>
              </Grid>
              <Grid item xs={6} md={2}>
                <Typography variant="body2" color="text.secondary">Actual Disbursed</Typography>
                <Typography variant="h6" color="success.main">{formatCurrency(totalActualDisbursed)}</Typography>
              </Grid>
              <Grid item xs={6} md={2}>
                <Typography variant="body2" color="text.secondary">Planned Disbursed</Typography>
                <Typography variant="h6" color="info.main">{formatCurrency(totalPlannedDisbursed)}</Typography>
              </Grid>
              <Grid item xs={6} md={2}>
                <Typography variant="body2" color="text.secondary">Total Disbursed</Typography>
                <Typography variant="h6" color="primary.main">
                  {formatCurrency(totalDisbursed)}
                </Typography>
              </Grid>
              <Grid item xs={6} md={2}>
                <Typography variant="body2" color="text.secondary">Pending Amount</Typography>
                <Typography variant="h6" color={pendingAmount > 0 ? "warning.main" : "success.main"}>
                  {formatCurrency(pendingAmount)}
                </Typography>
              </Grid>
              <Grid item xs={6} md={2}>
                <Typography variant="body2" color="text.secondary">Progress</Typography>
                <Typography variant="h6">
                  {sanctionAmount > 0 ? ((totalDisbursed / sanctionAmount) * 100).toFixed(1) : 0}%
                </Typography>
              </Grid>
            </Grid>
            {!validateTotalAmount() && (
              <Alert severity="error" sx={{ mt: 2 }}>
                Total disbursement amount exceeds sanctioned loan amount!
              </Alert>
            )}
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
      <Box sx={{ mb: 3, display: 'flex', gap: 2, alignItems: 'center' }}>
        <Button
          variant="contained"
          startIcon={<Add />}
          onClick={() => setDialogOpen(true)}
          disabled={!selectedLoan || pendingAmount <= 0}
        >
          Add Actual Disbursement
        </Button>
        <Button
          variant="outlined"
          startIcon={<Refresh />}
          onClick={fetchDisbursements}
          disabled={!selectedLoan || loading}
        >
          Refresh
        </Button>
        {kfsRegenerating && (
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <CircularProgress size={20} />
            <Typography variant="body2" color="text.secondary">
              Regenerating KFS...
            </Typography>
          </Box>
        )}
        {hasUnsavedChanges && (
          <Chip 
            label="Unsaved Changes" 
            color="warning" 
            size="small" 
            icon={<History />}
          />
        )}
      </Box>

      {/* Actual Disbursements Section (Locked) */}
      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <Lock color="error" />
            Actual Disbursements ({actualDisbursements.length})
            <Chip label="Locked" color="error" size="small" />
          </Typography>
          
          {loading ? (
            <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
              <CircularProgress />
            </Box>
          ) : actualDisbursements.length > 0 ? (
            <TableContainer component={Paper} variant="outlined">
              <Table>
                <TableHead>
                  <TableRow sx={{ bgcolor: 'error.50' }}>
                    <TableCell>Date</TableCell>
                    <TableCell>Amount</TableCell>
                    <TableCell>Mode</TableCell>
                    <TableCell>Cumulative Balance</TableCell>
                    <TableCell>Status</TableCell>
                    <TableCell>Description</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {actualDisbursements.map((disbursement) => (
                    <TableRow key={disbursement.disbursementId} sx={{ bgcolor: 'grey.50' }}>
                      <TableCell>
                        {new Date(disbursement.disbursementDate).toLocaleDateString()}
                      </TableCell>
                      <TableCell>
                        <Typography variant="body2" fontWeight="bold">
                          {formatCurrency(disbursement.amount)}
                        </Typography>
                      </TableCell>
                      <TableCell>{disbursement.mode}</TableCell>
                      <TableCell>{formatCurrency(disbursement.cumulativeBalance)}</TableCell>
                      <TableCell>
                        <Chip 
                          label="Disbursed" 
                          color="success" 
                          size="small" 
                        />
                      </TableCell>
                      <TableCell>
                        <Typography variant="body2" color="text.secondary">
                          {disbursement.description || '-'}
                        </Typography>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          ) : (
            <Box sx={{ textAlign: 'center', py: 4, bgcolor: 'grey.50', borderRadius: 1 }}>
              <Lock sx={{ fontSize: 48, color: 'text.secondary', mb: 2 }} />
              <Typography variant="h6" gutterBottom>
                No Actual Disbursements Yet
              </Typography>
              <Typography color="text.secondary">
                Actual disbursements will appear here once processed.
              </Typography>
            </Box>
          )}
        </CardContent>
      </Card>

      <Divider sx={{ my: 3 }} />

      {/* Planned Disbursements Section (Editable) */}
      <Card>
        <CardContent>
          <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <LockOpen color="success" />
            Planned Disbursements ({plannedDisbursements.length})
            <Chip label="Editable" color="success" size="small" />
          </Typography>
          
          {plannedDisbursements.length > 0 ? (
            <TableContainer component={Paper} variant="outlined">
              <Table>
                <TableHead>
                  <TableRow sx={{ bgcolor: 'success.50' }}>
                    <TableCell>Planned Date</TableCell>
                    <TableCell>Planned Amount</TableCell>
                    <TableCell>Mode</TableCell>
                    <TableCell>Description</TableCell>
                    <TableCell>Actions</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {plannedDisbursements.map((disbursement) => (
                    <TableRow key={disbursement.disbursementId} sx={{ bgcolor: 'success.25' }}>
                      <TableCell>
                        {disbursement.isEditing ? (
                          <TextField
                            type="date"
                            value={disbursement.disbursementDate}
                            onChange={(e) => handleDisbursementFieldChange(
                              disbursement.disbursementId, 
                              'disbursementDate', 
                              e.target.value
                            )}
                            size="small"
                            InputLabelProps={{ shrink: true }}
                          />
                        ) : (
                          new Date(disbursement.disbursementDate).toLocaleDateString()
                        )}
                      </TableCell>
                      <TableCell>
                        {disbursement.isEditing ? (
                          <TextField
                            type="number"
                            value={disbursement.amount}
                            onChange={(e) => handleDisbursementFieldChange(
                              disbursement.disbursementId, 
                              'amount', 
                              parseFloat(e.target.value) || 0
                            )}
                            size="small"
                            inputProps={{ min: 0, step: 1000 }}
                          />
                        ) : (
                          <Typography variant="body2" fontWeight="bold">
                            {formatCurrency(disbursement.amount)}
                          </Typography>
                        )}
                      </TableCell>
                      <TableCell>
                        {disbursement.isEditing ? (
                          <FormControl size="small" sx={{ minWidth: 80 }}>
                            <Select
                              value={disbursement.mode}
                              onChange={(e) => handleDisbursementFieldChange(
                                disbursement.disbursementId, 
                                'mode', 
                                e.target.value
                              )}
                            >
                              <MenuItem value="NEFT">NEFT</MenuItem>
                              <MenuItem value="RTGS">RTGS</MenuItem>
                              <MenuItem value="IMPS">IMPS</MenuItem>
                              <MenuItem value="CHEQUE">Cheque</MenuItem>
                              <MenuItem value="CASH">Cash</MenuItem>
                            </Select>
                          </FormControl>
                        ) : (
                          disbursement.mode
                        )}
                      </TableCell>
                      <TableCell>
                        {disbursement.isEditing ? (
                          <TextField
                            value={disbursement.description || ''}
                            onChange={(e) => handleDisbursementFieldChange(
                              disbursement.disbursementId, 
                              'description', 
                              e.target.value
                            )}
                            size="small"
                            placeholder="Description"
                          />
                        ) : (
                          <Typography variant="body2" color="text.secondary">
                            {disbursement.description || '-'}
                          </Typography>
                        )}
                      </TableCell>
                      <TableCell>
                        {disbursement.isEditing ? (
                          <Box sx={{ display: 'flex', gap: 1 }}>
                            <Tooltip title="Save Changes">
                              <IconButton 
                                color="success" 
                                size="small"
                                onClick={() => handleSaveEdit(disbursement.disbursementId)}
                                disabled={loading}
                              >
                                <Save />
                              </IconButton>
                            </Tooltip>
                            <Tooltip title="Cancel Edit">
                              <IconButton 
                                color="error" 
                                size="small"
                                onClick={() => handleCancelEdit(disbursement.disbursementId)}
                              >
                                <Cancel />
                              </IconButton>
                            </Tooltip>
                          </Box>
                        ) : (
                          <Tooltip title="Edit Planned Disbursement">
                            <IconButton 
                              color="primary" 
                              size="small"
                              onClick={() => handleEditDisbursement(disbursement.disbursementId)}
                            >
                              <Edit />
                            </IconButton>
                          </Tooltip>
                        )}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          ) : (
            <Box sx={{ textAlign: 'center', py: 4, bgcolor: 'success.25', borderRadius: 1 }}>
              <LockOpen sx={{ fontSize: 48, color: 'success.main', mb: 2 }} />
              <Typography variant="h6" gutterBottom>
                No Planned Disbursements
              </Typography>
              <Typography color="text.secondary">
                Planned disbursements can be added and edited here.
              </Typography>
            </Box>
          )}
        </CardContent>
      </Card>

      {/* Add Disbursement Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Add Actual Disbursement</DialogTitle>
        <DialogContent>
          <Grid container spacing={2} sx={{ mt: 1 }}>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Disbursement Amount (₹)"
                type="number"
                value={formData.amount}
                onChange={(e) => handleInputChange('amount', e.target.value)}
                placeholder={`Max: ${formatCurrency(pendingAmount)}`}
                inputProps={{ 
                  min: 1, 
                  max: pendingAmount > 0 ? pendingAmount : undefined,
                  step: 1000 
                }}
                required
              />
            </Grid>

            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Disbursement Date"
                type="date"
                value={formData.disbursementDate}
                onChange={(e) => handleInputChange('disbursementDate', e.target.value)}
                InputLabelProps={{ shrink: true }}
                required
              />
            </Grid>

            <Grid item xs={12}>
              <FormControl fullWidth>
                <InputLabel>Disbursement Mode</InputLabel>
                <Select
                  value={formData.mode}
                  onChange={(e) => handleInputChange('mode', e.target.value)}
                >
                  <MenuItem value="NEFT">NEFT</MenuItem>
                  <MenuItem value="RTGS">RTGS</MenuItem>
                  <MenuItem value="IMPS">IMPS</MenuItem>
                  <MenuItem value="CHEQUE">Cheque</MenuItem>
                  <MenuItem value="CASH">Cash</MenuItem>
                  <MenuItem value="DD">Demand Draft</MenuItem>
                </Select>
              </FormControl>
            </Grid>

            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Beneficiary Account"
                value={formData.beneficiaryAccount}
                onChange={(e) => handleInputChange('beneficiaryAccount', e.target.value)}
                placeholder="Optional - Account number or details"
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
                placeholder="Optional - Disbursement purpose or notes"
              />
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Cancel</Button>
          <Button 
            onClick={handleAddDisbursement} 
            variant="contained"
            disabled={loading}
          >
            {loading ? 'Processing...' : 'Add Disbursement'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default DisbursementScreen;

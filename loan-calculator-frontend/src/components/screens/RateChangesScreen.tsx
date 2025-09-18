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
  CircularProgress
} from '@mui/material';
import { TrendingUp, Add, Refresh } from '@mui/icons-material';

interface RatePhase {
  ratePhaseId: string;
  effectiveFrom: string;
  effectiveTo?: string;
  benchmark: string;
  benchmarkRate: number;
  spread: number;
  finalRate: number;
  compoundingBasis: string;
  isActive: boolean;
}

interface RateChangesScreenProps {
  selectedLoan: any;
  onLoanSelect: (loan: any) => void;
  customerId: string;
}

const RateChangesScreen: React.FC<RateChangesScreenProps> = ({
  selectedLoan,
  customerId
}) => {
  const [ratePhases, setRatePhases] = useState<RatePhase[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [dialogOpen, setDialogOpen] = useState(false);

  const [formData, setFormData] = useState({
    effectiveFrom: new Date().toISOString().split('T')[0],
    benchmark: 'REPO_RATE',
    benchmarkRate: '6.5',
    spread: '2.5',
    compoundingBasis: 'MONTHLY'
  });

  useEffect(() => {
    if (selectedLoan) {
      fetchRatePhases();
    }
  }, [selectedLoan]);

  const fetchRatePhases = async () => {
    if (!selectedLoan) return;

    setLoading(true);
    setError(null);

    try {
      const response = await fetch(`/api/v2/loan/${selectedLoan.loanId}/rate-phases`);
      if (!response.ok) {
        throw new Error('Failed to fetch rate phases');
      }

      const data = await response.json();
      setRatePhases(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to fetch rate phases');
      setRatePhases([]);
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
    if (!formData.effectiveFrom) {
      setError('Please select an effective date');
      return false;
    }
    if (!formData.benchmarkRate || parseFloat(formData.benchmarkRate) < 0) {
      setError('Please enter a valid benchmark rate');
      return false;
    }
    if (!formData.spread || parseFloat(formData.spread) < 0) {
      setError('Please enter a valid spread');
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
      const rateChangeData = {
        effectiveFrom: formData.effectiveFrom,
        benchmark: formData.benchmark,
        benchmarkRate: parseFloat(formData.benchmarkRate),
        spread: parseFloat(formData.spread),
        finalRate: parseFloat(formData.benchmarkRate) + parseFloat(formData.spread),
        compoundingBasis: formData.compoundingBasis,
        createdBy: 'LMS_USER'
      };

      const response = await fetch(`/api/v2/loan/${selectedLoan.loanId}/rate-change`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(rateChangeData)
      });

      if (!response.ok) {
        const errorData = await response.text();
        throw new Error(errorData || 'Failed to add rate change');
      }

      setSuccess('Rate change added successfully!');
      setDialogOpen(false);
      
      // Reset form
      setFormData({
        effectiveFrom: new Date().toISOString().split('T')[0],
        benchmark: 'REPO_RATE',
        benchmarkRate: '6.5',
        spread: '2.5',
        compoundingBasis: 'MONTHLY'
      });

      // Refresh rate phases list
      fetchRatePhases();

    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to add rate change');
    } finally {
      setLoading(false);
    }
  };

  const getCurrentRate = () => {
    const activePhase = ratePhases.find(phase => phase.isActive);
    return activePhase?.finalRate || 0;
  };

  const getFinalRate = () => {
    const benchmarkRate = parseFloat(formData.benchmarkRate) || 0;
    const spread = parseFloat(formData.spread) || 0;
    return benchmarkRate + spread;
  };

  return (
    <Box>
      <Typography variant="h4" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
        <TrendingUp />
        Rate Changes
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
                <Typography variant="body2" color="text.secondary">Current Rate</Typography>
                <Typography variant="h6" color="primary">{(getCurrentRate() || 0).toFixed(2)}%</Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Rate Phases</Typography>
                <Typography variant="h6">{ratePhases.length}</Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Active Since</Typography>
                <Typography variant="h6">
                  {(() => {
                    const activePhase = ratePhases.find(p => p.isActive);
                    return activePhase?.effectiveFrom ? 
                      new Date(activePhase.effectiveFrom).toLocaleDateString() : 
                      'N/A';
                  })()}
                </Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Compounding</Typography>
                <Typography variant="h6">
                  {ratePhases.find(p => p.isActive)?.compoundingBasis || 'N/A'}
                </Typography>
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
              setError('Please select a loan first to add rate changes.');
              return;
            }
            setDialogOpen(true);
          }}
          disabled={!selectedLoan}
        >
          Add Rate Change
        </Button>
        <Button
          variant="outlined"
          startIcon={<Refresh />}
          onClick={fetchRatePhases}
          disabled={!selectedLoan || loading}
        >
          Refresh
        </Button>
      </Box>

      {/* Rate Phases Table */}
      <Card>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Rate Phase History ({ratePhases.length})
          </Typography>
          
          {loading ? (
            <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
              <CircularProgress />
            </Box>
          ) : ratePhases.length > 0 ? (
            <TableContainer component={Paper} variant="outlined">
              <Table>
                <TableHead>
                  <TableRow>
                    <TableCell>Effective From</TableCell>
                    <TableCell>Effective To</TableCell>
                    <TableCell>Benchmark</TableCell>
                    <TableCell>Benchmark Rate</TableCell>
                    <TableCell>Spread</TableCell>
                    <TableCell>Final Rate</TableCell>
                    <TableCell>Compounding</TableCell>
                    <TableCell>Status</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {ratePhases.map((phase) => (
                    <TableRow 
                      key={phase.ratePhaseId}
                      sx={{ bgcolor: phase.isActive ? 'action.selected' : 'inherit' }}
                    >
                      <TableCell>
                        {new Date(phase.effectiveFrom).toLocaleDateString()}
                      </TableCell>
                      <TableCell>
                        {phase.effectiveTo ? 
                          new Date(phase.effectiveTo).toLocaleDateString() : 
                          'Current'
                        }
                      </TableCell>
                      <TableCell>{phase.benchmark}</TableCell>
                      <TableCell>{(phase.benchmarkRate || 0).toFixed(2)}%</TableCell>
                      <TableCell>{(phase.spread || 0).toFixed(2)}%</TableCell>
                      <TableCell>
                        <Typography variant="body2" fontWeight="bold" color="primary">
                          {(phase.finalRate || 0).toFixed(2)}%
                        </Typography>
                      </TableCell>
                      <TableCell>{phase.compoundingBasis}</TableCell>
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
          ) : (
            <Box sx={{ textAlign: 'center', py: 4 }}>
              <TrendingUp sx={{ fontSize: 64, color: 'text.secondary', mb: 2 }} />
              <Typography variant="h6" gutterBottom>
                No Rate Changes Yet
              </Typography>
              <Typography color="text.secondary">
                Add the first rate phase to define loan interest structure.
              </Typography>
            </Box>
          )}
        </CardContent>
      </Card>

      {/* Add Rate Change Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Add Rate Change</DialogTitle>
        <DialogContent>
          <Grid container spacing={2} sx={{ mt: 1 }}>
            <Grid item xs={12}>
              <TextField
                fullWidth
                label="Effective From Date"
                type="date"
                value={formData.effectiveFrom}
                onChange={(e) => handleInputChange('effectiveFrom', e.target.value)}
                InputLabelProps={{ shrink: true }}
                required
              />
            </Grid>

            <Grid item xs={12}>
              <FormControl fullWidth>
                <InputLabel>Benchmark</InputLabel>
                <Select
                  value={formData.benchmark}
                  onChange={(e) => handleInputChange('benchmark', e.target.value)}
                >
                  <MenuItem value="REPO_RATE">Repo Rate</MenuItem>
                  <MenuItem value="MCLR">MCLR</MenuItem>
                  <MenuItem value="PRIME_RATE">Prime Rate</MenuItem>
                  <MenuItem value="LIBOR">LIBOR</MenuItem>
                  <MenuItem value="FIXED">Fixed Rate</MenuItem>
                  <MenuItem value="EXTERNAL_BENCHMARK">External Benchmark</MenuItem>
                </Select>
              </FormControl>
            </Grid>

            <Grid item xs={6}>
              <TextField
                fullWidth
                label="Benchmark Rate (%)"
                type="number"
                value={formData.benchmarkRate}
                onChange={(e) => handleInputChange('benchmarkRate', e.target.value)}
                inputProps={{ min: 0, max: 50, step: 0.01 }}
                required
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                fullWidth
                label="Spread (%)"
                type="number"
                value={formData.spread}
                onChange={(e) => handleInputChange('spread', e.target.value)}
                inputProps={{ min: 0, max: 20, step: 0.01 }}
                required
              />
            </Grid>

            <Grid item xs={12}>
              <FormControl fullWidth>
                <InputLabel>Compounding Basis</InputLabel>
                <Select
                  value={formData.compoundingBasis}
                  onChange={(e) => handleInputChange('compoundingBasis', e.target.value)}
                >
                  <MenuItem value="MONTHLY">Monthly</MenuItem>
                  <MenuItem value="QUARTERLY">Quarterly</MenuItem>
                  <MenuItem value="HALF_YEARLY">Half Yearly</MenuItem>
                  <MenuItem value="YEARLY">Yearly</MenuItem>
                  <MenuItem value="DAILY">Daily</MenuItem>
                </Select>
              </FormControl>
            </Grid>

            {/* Rate Preview */}
            <Grid item xs={12}>
              <Paper sx={{ p: 2, bgcolor: 'grey.50' }}>
                <Typography variant="subtitle2" gutterBottom>
                  Rate Calculation Preview
                </Typography>
                <Typography variant="body2">
                  Benchmark Rate: {formData.benchmarkRate}%
                </Typography>
                <Typography variant="body2">
                  + Spread: {formData.spread}%
                </Typography>
                <Typography variant="h6" color="primary" sx={{ mt: 1 }}>
                  = Final Rate: {(getFinalRate() || 0).toFixed(2)}%
                </Typography>
              </Paper>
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
            {loading ? 'Processing...' : 'Add Rate Change'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default RateChangesScreen;

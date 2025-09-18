import React, { useState, useEffect } from 'react';
import {
  Box,
  Button,
  Card,
  CardContent,
  Collapse,
  CircularProgress,
  Divider,
  Fade,
  FormControl,
  Grid,
  Chip,
  IconButton,
  InputAdornment,
  InputLabel,
  MenuItem,
  Paper,
  Select,
  TextField,
  Typography,
  Zoom,
  Alert,
} from '@mui/material';
import {
  Calculate as CalculateIcon,
  ExpandMore as ExpandMoreIcon,
  ExpandLess as ExpandLessIcon,
  Info as InfoIcon,
  TrendingUp as TrendingUpIcon,
  AccountBalance as AccountBalanceIcon,
  Schedule as ScheduleIcon,
  Description as DescriptionIcon,
  Save as SaveIcon,
} from '@mui/icons-material';
import { useDispatch, useSelector } from 'react-redux';
import { RootState, AppDispatch } from '../store/store';
import { updateFormData, calculateLoan, fetchAmortizationSchedule } from '../store/loanSlice';
import { LoanFormData, DisbursalSchedule } from '../types/loan';
import DisbursalScheduleManager from './DisbursalScheduleManager';
import AmortizationSchedule from './AmortizationSchedule';

interface FormErrors {
  principal?: string;
  tenure?: string;
  benchmark?: string;
  spread?: string;
  moratoriumMonths?: string;
  partialEMI?: string;
}

interface LoanSetupFormProps {
  customerId?: string;
}

const LoanSetupForm: React.FC<LoanSetupFormProps> = ({ customerId }) => {
  const dispatch = useDispatch();
  const formData = useSelector((state: RootState) => state.loan.formData);
  const loading = useSelector((state: RootState) => state.loan.loading);
  const currentLoan = useSelector((state: RootState) => state.loan.currentLoan);
  const amortizationSchedule = useSelector((state: RootState) => state.loan.amortizationSchedule);
  const reduxCustomerId = useSelector((state: RootState) => state.loan.customerId);
  
  const [errors, setErrors] = useState<FormErrors>({});
  const [expandedSections, setExpandedSections] = useState({
    basic: true,
    advanced: false,
    disbursal: false,
  });

  // Initialize form with default values
  useEffect(() => {
    if (!formData.principal) {
      const today = new Date();
      dispatch(updateFormData({
        principal: 1000000,
        tenure: 60,
        startYear: today.getFullYear(),
        startMonth: today.getMonth() + 1,
        startDay: today.getDate(),
        loanType: 1,
        option: 1,
        benchmark: 8.5,
        spread: 2.5,
        compoundingFrequency: 'MONTHLY' as const,
        moratoriumMonths: 0,
        moratoriumType: -1,
        ratePhases: [{
          months: 60,
          annualRate: 11.0,
          moratoriumMonths: 0,
          moratoriumType: -1
        }],
        disbursalSchedule: [{
          id: '1',
          amount: 1000000,
          disbursalDay: today.getDate(),
          disbursalMonth: today.getMonth() + 1,
          disbursalYear: today.getFullYear(),
          description: 'Initial Disbursement'
        }]
      }));
    }
  }, [dispatch, formData.principal]);

  const validateForm = (): boolean => {
    const newErrors: FormErrors = {};
    
    if (!formData.principal || formData.principal <= 0) {
      newErrors.principal = 'Principal amount must be greater than 0';
    }
    
    if (!formData.tenure || formData.tenure <= 0) {
      newErrors.tenure = 'Tenure must be greater than 0 months';
    }
    
    if (formData.benchmark < 0) {
      newErrors.benchmark = 'Benchmark rate cannot be negative';
    }
    
    if (formData.spread < 0) {
      newErrors.spread = 'Spread cannot be negative';
    }
    
    if (formData.moratoriumMonths && formData.moratoriumMonths < 0) {
      newErrors.moratoriumMonths = 'Moratorium months cannot be negative';
    }
    
    if (formData.partialEMI && formData.partialEMI < 0) {
      newErrors.partialEMI = 'Partial EMI cannot be negative';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleInputChange = (field: keyof LoanFormData) => (
    event: React.ChangeEvent<HTMLInputElement> | { target: { value: unknown } }
  ) => {
    const value = event.target.value;
    
    // Convert to number for numeric fields
    let processedValue: any = value;
    if (['principal', 'tenure', 'benchmark', 'spread', 'moratoriumMonths', 'partialEMI'].includes(field)) {
      processedValue = value === '' ? 0 : Number(value);
      if (isNaN(processedValue)) return;
    }
    
    dispatch(updateFormData({ [field]: processedValue }));
    
    // Clear error when user starts typing
    if (errors[field as keyof FormErrors]) {
      setErrors(prev => ({ ...prev, [field]: undefined }));
    }
    
    // Update rate phases when benchmark or spread changes
    if (field === 'benchmark' || field === 'spread') {
      const newRate = (field === 'benchmark' ? processedValue : formData.benchmark) + 
                     (field === 'spread' ? processedValue : formData.spread);
      
      const updatedRatePhases = [...(formData.ratePhases || [])];
      if (updatedRatePhases.length > 0) {
        updatedRatePhases[0] = { ...updatedRatePhases[0], annualRate: newRate };
        dispatch(updateFormData({ ratePhases: updatedRatePhases }));
      }
    }
  };

  const handleSelectChange = (field: keyof LoanFormData) => (event: any) => {
    const value = event.target.value;
    dispatch(updateFormData({ [field]: value }));
  };

  const handleDisbursalScheduleUpdate = (schedule: DisbursalSchedule[]) => {
    dispatch(updateFormData({ disbursalSchedule: schedule }));
  };

  const handleCalculateLoan = async () => {
    try {
      const effectiveCustomerId = reduxCustomerId || customerId || '';
      console.log('=== LOAN CALCULATION DEBUG ===');
      console.log('Customer ID being passed:', effectiveCustomerId);
      console.log('Redux Customer ID:', reduxCustomerId);
      console.log('Prop Customer ID:', customerId);
      console.log('Form data:', formData);
      console.log('===============================');
      await dispatch(calculateLoan({ formData, customerId: effectiveCustomerId }) as any);
    } catch (error) {
      console.error('Error calculating loan:', error);
    }
  };

  const toggleSection = (section: keyof typeof expandedSections) => {
    setExpandedSections(prev => ({
      ...prev,
      [section]: !prev[section]
    }));
  };

  const effectiveRate = (formData.benchmark || 0) + (formData.spread || 0);

  const currentYear = new Date().getFullYear();
  const years = Array.from({ length: 10 }, (_, i) => currentYear - 1 + i);
  const months = [
    'January', 'February', 'March', 'April', 'May', 'June',
    'July', 'August', 'September', 'October', 'November', 'December'
  ];

  return (
    <>
    <Card sx={{ maxWidth: 1200, mx: 'auto', my: 4 }}>
      <CardContent sx={{ p: 0 }}>
        {/* Header */}
        <Box sx={{ p: 3, pb: 2 }}>
          <Box display="flex" alignItems="center" gap={2} mb={1}>
            <AccountBalanceIcon color="primary" />
            <Typography variant="h5" fontWeight={700}>
              Loan Configuration
            </Typography>
          </Box>
          <Typography variant="body2" color="text.secondary">
            Configure your loan parameters and calculation settings
          </Typography>
        </Box>

        {Object.keys(errors).length > 0 && (
          <Alert severity="error" sx={{ mb: 2 }}>
            Please fix the form errors before proceeding.
          </Alert>
        )}

        {/* Basic Information Section */}
        <Box sx={{ px: 3 }}>
          <Box
            display="flex"
            alignItems="center"
            justifyContent="space-between"
            sx={{
              py: 2,
              cursor: 'pointer',
              borderRadius: 2,
              px: 2,
              mx: -2,
              '&:hover': { bgcolor: 'grey.50' },
            }}
            onClick={() => toggleSection('basic')}
          >
            <Box display="flex" alignItems="center" gap={2}>
              <TrendingUpIcon color="primary" fontSize="small" />
              <Typography variant="h6" fontWeight={600}>
                Basic Information
              </Typography>
            </Box>
            <IconButton size="small">
              {expandedSections.basic ? <ExpandLessIcon /> : <ExpandMoreIcon />}
            </IconButton>
          </Box>

          <Collapse in={expandedSections.basic}>
            <Box sx={{ pb: 3 }}>
              <Grid container spacing={3}>
                {/* Principal Amount */}
                <Grid item xs={12} md={6}>
                  <TextField
                    fullWidth
                    label="Principal Amount"
                    type="number"
                    value={formData.principal || ''}
                    onChange={handleInputChange('principal')}
                    error={!!errors.principal}
                    helperText={errors.principal || 'Total loan amount'}
                    InputProps={{
                      startAdornment: <InputAdornment position="start">₹</InputAdornment>,
                    }}
                    inputProps={{
                      min: 1,
                      step: 1000,
                    }}
                  />
                </Grid>

                {/* Tenure */}
                <Grid item xs={12} md={6}>
                  <TextField
                    fullWidth
                    label="Loan Tenure"
                    type="number"
                    value={formData.tenure || ''}
                    onChange={handleInputChange('tenure')}
                    error={!!errors.tenure}
                    helperText={errors.tenure || 'Duration in months'}
                    InputProps={{
                      endAdornment: <InputAdornment position="end">months</InputAdornment>,
                    }}
                    inputProps={{
                      min: 1,
                      max: 360,
                    }}
                  />
                </Grid>

                {/* Start Year */}
                <Grid item xs={12} md={4}>
                  <FormControl fullWidth>
                    <InputLabel>Start Year</InputLabel>
                    <Select
                      value={formData.startYear || currentYear}
                      onChange={handleSelectChange('startYear')}
                      label="Start Year"
                    >
                      {years.map(year => (
                        <MenuItem key={year} value={year}>{year}</MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                </Grid>

                {/* Start Month */}
                <Grid item xs={12} md={4}>
                  <FormControl fullWidth>
                    <InputLabel>Start Month</InputLabel>
                    <Select
                      value={formData.startMonth || 1}
                      onChange={handleSelectChange('startMonth')}
                      label="Start Month"
                    >
                      {months.map((month, index) => (
                        <MenuItem key={index + 1} value={index + 1}>{month}</MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                </Grid>

                {/* Start Day */}
                <Grid item xs={12} md={4}>
                  <FormControl fullWidth>
                    <InputLabel>Start Day</InputLabel>
                    <Select
                      value={formData.startDay || 1}
                      onChange={handleSelectChange('startDay')}
                      label="Start Day"
                    >
                      {Array.from({ length: 31 }, (_, i) => i + 1).map(day => (
                        <MenuItem key={day} value={day}>{day}</MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                </Grid>

                {/* Loan Type */}
                <Grid item xs={12} md={6}>
                  <FormControl fullWidth>
                    <InputLabel>Loan Type</InputLabel>
                    <Select
                      value={formData.loanType || 1}
                      onChange={handleSelectChange('loanType')}
                      label="Loan Type"
                    >
                      <MenuItem value={1}>Fixed Tenure</MenuItem>
                      <MenuItem value={2}>Fixed EMI</MenuItem>
                    </Select>
                  </FormControl>
                </Grid>

                {/* Compounding Frequency */}
                <Grid item xs={12} md={6}>
                  <FormControl fullWidth>
                    <InputLabel>Compounding Frequency</InputLabel>
                    <Select
                      value={formData.compoundingFrequency || 'MONTHLY'}
                      onChange={handleSelectChange('compoundingFrequency')}
                      label="Compounding Frequency"
                    >
                      <MenuItem value="DAILY">Daily</MenuItem>
                      <MenuItem value="MONTHLY">Monthly</MenuItem>
                    </Select>
                  </FormControl>
                </Grid>

                {/* Interest Rate Section */}
                <Grid item xs={12}>
                  <Divider sx={{ my: 2 }} />
                  <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                    <TrendingUpIcon color="primary" fontSize="small" />
                    Interest Rate Configuration
                  </Typography>
                </Grid>

                {/* Benchmark Rate */}
                <Grid item xs={12} md={6}>
                  <TextField
                    fullWidth
                    label="Benchmark Rate"
                    type="number"
                    value={formData.benchmark || ''}
                    onChange={handleInputChange('benchmark')}
                    error={!!errors.benchmark}
                    helperText={errors.benchmark || 'Base rate (e.g., Repo Rate)'}
                    InputProps={{
                      endAdornment: <InputAdornment position="end">%</InputAdornment>,
                    }}
                    inputProps={{
                      min: 0,
                      step: 0.1,
                    }}
                  />
                </Grid>

                {/* Spread */}
                <Grid item xs={12} md={6}>
                  <TextField
                    fullWidth
                    label="Spread"
                    type="number"
                    value={formData.spread || ''}
                    onChange={handleInputChange('spread')}
                    error={!!errors.spread}
                    helperText={errors.spread || 'Additional rate over benchmark'}
                    InputProps={{
                      startAdornment: <InputAdornment position="start">+</InputAdornment>,
                      endAdornment: <InputAdornment position="end">%</InputAdornment>,
                    }}
                    inputProps={{
                      min: 0,
                      step: 0.1,
                    }}
                  />
                </Grid>

                {/* Effective Rate Display */}
                <Grid item xs={12}>
                  <Fade in={effectiveRate > 0}>
                    <Box
                      sx={{
                        p: 2,
                        bgcolor: 'primary.50',
                        borderRadius: 2,
                        border: '1px solid',
                        borderColor: 'primary.200',
                        display: 'flex',
                        alignItems: 'center',
                        gap: 2,
                      }}
                    >
                      <Typography variant="subtitle1" fontWeight={600}>
                        Effective Interest Rate:
                      </Typography>
                      <Chip 
                        label={`${effectiveRate.toFixed(2)}%`}
                        color="primary"
                        size="medium"
                        sx={{ fontWeight: 700, fontSize: '0.9rem' }}
                      />
                      <Typography variant="body2" color="text.secondary">
                        ({formData.benchmark || 0}% + {formData.spread || 0}%)
                      </Typography>
                    </Box>
                  </Fade>
                </Grid>
              </Grid>
            </Box>
          </Collapse>
        </Box>

        {/* Advanced Settings Section */}
        <Box sx={{ px: 3 }}>
          <Divider sx={{ mb: 2 }} />
          <Box
            display="flex"
            alignItems="center"
            justifyContent="space-between"
            sx={{
              py: 2,
              cursor: 'pointer',
              borderRadius: 2,
              px: 2,
              mx: -2,
              '&:hover': { bgcolor: 'grey.50' },
            }}
            onClick={() => toggleSection('advanced')}
          >
            <Box display="flex" alignItems="center" gap={2}>
              <ScheduleIcon color="primary" fontSize="small" />
              <Typography variant="h6" fontWeight={600}>
                Advanced Settings
              </Typography>
            </Box>
            <IconButton size="small">
              {expandedSections.advanced ? <ExpandLessIcon /> : <ExpandMoreIcon />}
            </IconButton>
          </Box>

          <Collapse in={expandedSections.advanced}>
            <Box sx={{ pb: 3 }}>
              <Grid container spacing={3}>
                {/* Moratorium Months */}
                <Grid item xs={12} md={6}>
                  <TextField
                    fullWidth
                    label="Moratorium Months"
                    type="number"
                    value={formData.moratoriumMonths || 0}
                    onChange={handleInputChange('moratoriumMonths')}
                    error={!!errors.moratoriumMonths}
                    helperText={errors.moratoriumMonths || 'Months with reduced/deferred payments'}
                    inputProps={{
                      min: 0,
                      max: 60,
                    }}
                  />
                </Grid>

                {/* Moratorium Type */}
                <Grid item xs={12} md={6}>
                  <FormControl fullWidth>
                    <InputLabel>Moratorium Type</InputLabel>
                    <Select
                      value={formData.moratoriumType !== undefined ? formData.moratoriumType : -1}
                      onChange={handleSelectChange('moratoriumType')}
                      label="Moratorium Type"
                    >
                      <MenuItem value={-1}>No Moratorium</MenuItem>
                      <MenuItem value={0}>Interest Only</MenuItem>
                      <MenuItem value={1}>EMI Deferment (₹0 EMI)</MenuItem>
                      <MenuItem value={2}>Partial EMI</MenuItem>
                    </Select>
                  </FormControl>
                </Grid>

                {/* Partial EMI - Only show when Partial EMI moratorium is selected */}
                {formData.moratoriumType === 2 && (
                  <Zoom in={formData.moratoriumType === 2}>
                    <Grid item xs={12} md={6}>
                      <TextField
                        fullWidth
                        label="Partial EMI Amount"
                        type="number"
                        value={formData.partialEMI || 0}
                        onChange={handleInputChange('partialEMI')}
                        error={!!errors.partialEMI}
                        helperText={errors.partialEMI || 'Fixed partial EMI during moratorium'}
                        InputProps={{
                          startAdornment: <InputAdornment position="start">₹</InputAdornment>,
                        }}
                        inputProps={{
                          min: 0,
                        }}
                      />
                    </Grid>
                  </Zoom>
                )}
              </Grid>
            </Box>
          </Collapse>
        </Box>

        {/* Disbursal Schedule Section */}
        <Box sx={{ px: 3 }}>
          <Divider sx={{ mb: 2 }} />
          <Box
            display="flex"
            alignItems="center"
            justifyContent="space-between"
            sx={{
              py: 2,
              cursor: 'pointer',
              borderRadius: 2,
              px: 2,
              mx: -2,
              '&:hover': { bgcolor: 'grey.50' },
            }}
            onClick={() => toggleSection('disbursal')}
          >
            <Box display="flex" alignItems="center" gap={2}>
              <ScheduleIcon color="primary" fontSize="small" />
              <Typography variant="h6" fontWeight={600}>
                Disbursal Schedule
              </Typography>
            </Box>
            <IconButton size="small">
              {expandedSections.disbursal ? <ExpandLessIcon /> : <ExpandMoreIcon />}
            </IconButton>
          </Box>

          <Collapse in={expandedSections.disbursal}>
            <Box sx={{ pb: 3 }}>
              <DisbursalScheduleManager
                disbursalSchedule={formData.disbursalSchedule || []}
                onUpdate={handleDisbursalScheduleUpdate}
                totalPrincipal={formData.principal || 0}
              />
            </Box>
          </Collapse>
        </Box>

        {/* Calculate Button */}
        <Box sx={{ p: 3, pt: 2 }}>
          <Button
            variant="contained"
            size="large"
            onClick={handleCalculateLoan}
            disabled={loading}
            fullWidth
            startIcon={loading ? <CircularProgress size={20} color="inherit" /> : <CalculateIcon />}
            sx={{
              py: 1.5,
              fontSize: '1rem',
              fontWeight: 600,
              boxShadow: 3,
              '&:hover': {
                boxShadow: 6,
              },
            }}
          >
            {loading ? 'Calculating Loan...' : 'Calculate Loan & Generate KFS'}
          </Button>
        </Box>
      </CardContent>
    </Card>

    {/* KFS Display Section - Shows after successful calculation */}
    {currentLoan && (
      <Card sx={{ mt: 3, border: '2px solid', borderColor: 'success.main' }}>
        <CardContent>
          <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
            <DescriptionIcon sx={{ mr: 2, color: 'success.main' }} />
            <Typography variant="h6" color="success.main" fontWeight={600}>
              Key Fact Sheet (Initial Projection)
            </Typography>
          </Box>

          <Alert severity="info" sx={{ mb: 3 }}>
            This KFS is based on your planned disbursal schedule and initial rate configuration. 
            The actual KFS will be updated based on real disbursements and rate changes.
          </Alert>

          <Grid container spacing={3}>
            {/* Loan Summary */}
            <Grid item xs={12} md={6}>
              <Paper sx={{ p: 2, bgcolor: 'grey.50' }}>
                <Typography variant="subtitle1" fontWeight={600} gutterBottom>
                  Loan Summary
                </Typography>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2">Principal Amount:</Typography>
                  <Typography variant="body2" fontWeight={600}>
                    ₹{formData.principal?.toLocaleString('en-IN')}
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2">Tenure:</Typography>
                  <Typography variant="body2" fontWeight={600}>
                    {formData.tenure} months
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2">Interest Rate:</Typography>
                  <Typography variant="body2" fontWeight={600}>
                    {(formData.benchmark + formData.spread).toFixed(2)}%
                  </Typography>
                </Box>
                {(formData.moratoriumMonths && formData.moratoriumMonths > 0) && (
                  <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                    <Typography variant="body2">Moratorium:</Typography>
                    <Typography variant="body2" fontWeight={600}>
                      {formData.moratoriumMonths} months
                    </Typography>
                  </Box>
                )}
              </Paper>
            </Grid>

            {/* Financial Summary */}
            <Grid item xs={12} md={6}>
              <Paper sx={{ p: 2, bgcolor: 'grey.50' }}>
                <Typography variant="subtitle1" fontWeight={600} gutterBottom>
                  Financial Summary
                </Typography>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2">Loan ID:</Typography>
                  <Typography variant="body2" fontWeight={600} sx={{ fontFamily: 'monospace' }}>
                    {currentLoan?.loanId}
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2">Total Interest:</Typography>
                  <Typography variant="body2" fontWeight={600} color="warning.main">
                    ₹{(currentLoan as any)?.summary?.totalInterest?.toLocaleString('en-IN') || 'Calculating...'}
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2">Total Amount:</Typography>
                  <Typography variant="body2" fontWeight={600} color="error.main">
                    ₹{(currentLoan as any)?.summary?.totalAmount?.toLocaleString('en-IN') || 'Calculating...'}
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2">Monthly EMI:</Typography>
                  <Typography variant="body2" fontWeight={600} color="primary.main">
                    ₹{(currentLoan as any)?.summary?.monthlyEMI?.toLocaleString('en-IN') || 'Calculating...'}
                  </Typography>
                </Box>
              </Paper>
            </Grid>

            {/* Disbursal Schedule Preview */}
            <Grid item xs={12}>
              <Paper sx={{ p: 2, bgcolor: 'grey.50' }}>
                <Typography variant="subtitle1" fontWeight={600} gutterBottom>
                  Planned Disbursal Schedule
                </Typography>
                <Box sx={{ maxHeight: 200, overflow: 'auto' }}>
                  {formData.disbursalSchedule?.map((disbursal, index) => (
                    <Box key={disbursal.id} sx={{ 
                      display: 'flex', 
                      justifyContent: 'space-between', 
                      py: 1,
                      borderBottom: index < formData.disbursalSchedule.length - 1 ? '1px solid' : 'none',
                      borderColor: 'divider'
                    }}>
                      <Typography variant="body2">
                        {disbursal.description} ({disbursal.disbursalDay}/{disbursal.disbursalMonth}/{disbursal.disbursalYear})
                      </Typography>
                      <Typography variant="body2" fontWeight={600}>
                        ₹{disbursal.amount.toLocaleString('en-IN')}
                      </Typography>
                    </Box>
                  ))}
                </Box>
              </Paper>
            </Grid>

            {/* Amortization Schedule Display */}
            {currentLoan && amortizationSchedule.length > 0 && (
              <Grid item xs={12}>
                <AmortizationSchedule />
              </Grid>
            )}

            {/* Action Buttons */}
            <Grid item xs={12}>
              <Box sx={{ display: 'flex', gap: 2, justifyContent: 'center', mt: 2 }}>
                <Button
                  variant="outlined"
                  onClick={() => currentLoan && dispatch(fetchAmortizationSchedule(currentLoan.loanId) as any)}
                  startIcon={<ScheduleIcon />}
                >
                  View Amortization Schedule
                </Button>
                <Button
                  variant="contained"
                  color="success"
                  startIcon={<SaveIcon />}
                >
                  Save Loan Configuration
                </Button>
              </Box>
            </Grid>
          </Grid>
        </CardContent>
      </Card>
    )}
    </>
  );
};

export default LoanSetupForm;

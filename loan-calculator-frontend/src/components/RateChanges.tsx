import React, { useState } from 'react';
import {
  Card,
  CardContent,
  Typography,
  Grid,
  TextField,
  Button,
  Box,
  Alert,
  InputAdornment,
  Chip,
} from '@mui/material';
import { TrendingUp as TrendingUpIcon, TrendingDown as TrendingDownIcon } from '@mui/icons-material';
import { useDispatch, useSelector } from 'react-redux';
import { RootState, AppDispatch } from '../store/store';
import { updateBenchmark, calculateLoan } from '../store/loanSlice';

const RateChanges: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();
  const { formData, currentLoan, loading } = useSelector((state: RootState) => state.loan);
  const [newBenchmark, setNewBenchmark] = useState(formData.benchmark);

  const currentEffectiveRate = formData.benchmark + formData.spread;
  const newEffectiveRate = newBenchmark + formData.spread;
  const rateChange = newEffectiveRate - currentEffectiveRate;

  const handleUpdateRate = () => {
    dispatch(updateBenchmark(newBenchmark));
    // Automatically recalculate loan with new rate
    const updatedFormData = { ...formData, benchmark: newBenchmark };
    dispatch(calculateLoan({ formData: updatedFormData }) as any);
  };

  const isRateChanged = newBenchmark !== formData.benchmark;

  return (
    <Card>
      <CardContent>
        <Typography variant="h5" gutterBottom>
          Rate Changes
        </Typography>

        <Grid container spacing={3}>
          {/* Current Rate Display */}
          <Grid item xs={12} md={6}>
            <Box sx={{ p: 2, bgcolor: 'grey.50', borderRadius: 1 }}>
              <Typography variant="subtitle2" color="text.secondary">
                Current Effective Rate
              </Typography>
              <Typography variant="h4" color="primary">
                {currentEffectiveRate.toFixed(2)}%
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Benchmark: {formData.benchmark}% + Spread: {formData.spread}%
              </Typography>
            </Box>
          </Grid>

          {/* New Benchmark Input */}
          <Grid item xs={12} md={6}>
            <TextField
              fullWidth
              label="New Benchmark Rate"
              type="number"
              value={newBenchmark}
              onChange={(e: React.ChangeEvent<HTMLInputElement>) => setNewBenchmark(Number(e.target.value))}
              InputProps={{
                endAdornment: <InputAdornment position="end">%</InputAdornment>,
              }}
              inputProps={{
                step: "0.1"
              }}
              helperText="Update benchmark rate (e.g., Repo Rate change)"
            />
          </Grid>

          {/* Rate Change Preview */}
          {isRateChanged && (
            <Grid item xs={12}>
              <Alert 
                severity={rateChange > 0 ? 'warning' : 'success'}
                icon={rateChange > 0 ? <TrendingUpIcon /> : <TrendingDownIcon />}
              >
                <Box display="flex" alignItems="center" gap={2}>
                  <Typography>
                    New Effective Rate: <strong>{newEffectiveRate.toFixed(2)}%</strong>
                  </Typography>
                  <Chip
                    label={`${rateChange > 0 ? '+' : ''}${rateChange.toFixed(2)}%`}
                    color={rateChange > 0 ? 'warning' : 'success'}
                    size="small"
                  />
                </Box>
              </Alert>
            </Grid>
          )}

          {/* Update Button */}
          <Grid item xs={12}>
            <Button
              variant="contained"
              size="large"
              onClick={handleUpdateRate}
              disabled={!isRateChanged || loading}
              fullWidth
            >
              {loading ? 'Recalculating...' : 'Update Rate & Recalculate'}
            </Button>
          </Grid>

          {/* Impact Summary */}
          {currentLoan && isRateChanged && (
            <Grid item xs={12}>
              <Box sx={{ p: 2, bgcolor: 'info.light', borderRadius: 1, color: 'info.contrastText' }}>
                <Typography variant="h6" gutterBottom>
                  Rate Change Impact
                </Typography>
                <Typography variant="body2">
                  • Current loan calculated at {currentEffectiveRate.toFixed(2)}%
                </Typography>
                <Typography variant="body2">
                  • New rate will be {newEffectiveRate.toFixed(2)}%
                </Typography>
                <Typography variant="body2">
                  • Click "Update Rate & Recalculate" to see new EMI and schedule
                </Typography>
              </Box>
            </Grid>
          )}
        </Grid>
      </CardContent>
    </Card>
  );
};

export default RateChanges;

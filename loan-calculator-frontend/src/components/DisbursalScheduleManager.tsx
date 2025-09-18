import React from 'react';
import {
  Box,
  Button,
  Card,
  CardContent,
  FormControl,
  Grid,
  IconButton,
  InputAdornment,
  InputLabel,
  MenuItem,
  Select,
  TextField,
  Typography,
} from '@mui/material';
import { Add as AddIcon, Delete as DeleteIcon } from '@mui/icons-material';
import { DisbursalSchedule } from '../types/loan';

interface DisbursalScheduleManagerProps {
  disbursalSchedule: DisbursalSchedule[];
  onUpdate: (schedule: DisbursalSchedule[]) => void;
  totalPrincipal: number;
}

const DisbursalScheduleManager: React.FC<DisbursalScheduleManagerProps> = ({
  disbursalSchedule,
  onUpdate,
  totalPrincipal,
}) => {
  const currentYear = new Date().getFullYear();
  const years = Array.from({ length: 10 }, (_, i) => currentYear - 1 + i);
  const months = [
    'January', 'February', 'March', 'April', 'May', 'June',
    'July', 'August', 'September', 'October', 'November', 'December'
  ];

  const handleAddDisbursal = () => {
    const newDisbursal: DisbursalSchedule = {
      id: Date.now().toString(),
      amount: 0,
      disbursalDay: 1,
      disbursalMonth: 1,
      disbursalYear: currentYear,
      description: `Disbursal ${disbursalSchedule.length + 1}`,
    };
    onUpdate([...disbursalSchedule, newDisbursal]);
  };

  const handleRemoveDisbursal = (id: string) => {
    onUpdate(disbursalSchedule.filter(d => d.id !== id));
  };

  const handleUpdateDisbursal = (id: string, field: keyof DisbursalSchedule, value: any) => {
    onUpdate(
      disbursalSchedule.map(d =>
        d.id === id ? { ...d, [field]: value } : d
      )
    );
  };

  const totalDisbursed = disbursalSchedule.reduce((sum, d) => sum + d.amount, 0);
  const remainingAmount = totalPrincipal - totalDisbursed;

  return (
    <Box>
      <Typography variant="h6" sx={{ mb: 2 }}>
        Disbursal Schedule
      </Typography>
      
      {/* Summary */}
      <Card sx={{ mb: 2, bgcolor: 'background.paper' }}>
        <CardContent>
          <Grid container spacing={2}>
            <Grid item xs={4}>
              <Typography variant="body2" color="text.secondary">
                Total Principal
              </Typography>
              <Typography variant="h6">
                ₹{totalPrincipal.toLocaleString()}
              </Typography>
            </Grid>
            <Grid item xs={4}>
              <Typography variant="body2" color="text.secondary">
                Total Disbursed
              </Typography>
              <Typography variant="h6" color={totalDisbursed > totalPrincipal ? 'error' : 'primary'}>
                ₹{totalDisbursed.toLocaleString()}
              </Typography>
            </Grid>
            <Grid item xs={4}>
              <Typography variant="body2" color="text.secondary">
                Remaining
              </Typography>
              <Typography variant="h6" color={remainingAmount < 0 ? 'error' : 'success.main'}>
                ₹{remainingAmount.toLocaleString()}
              </Typography>
            </Grid>
          </Grid>
        </CardContent>
      </Card>

      {/* Disbursal Entries */}
      {disbursalSchedule.map((disbursal, index) => (
        <Card key={disbursal.id} sx={{ mb: 2 }}>
          <CardContent>
            <Grid container spacing={2} alignItems="center">
              <Grid item xs={12} md={3}>
                <TextField
                  fullWidth
                  label="Amount"
                  type="number"
                  value={disbursal.amount}
                  onChange={(e) => handleUpdateDisbursal(disbursal.id, 'amount', Number(e.target.value))}
                  InputProps={{
                    startAdornment: <InputAdornment position="start">₹</InputAdornment>,
                  }}
                  inputProps={{ min: "0" }}
                />
              </Grid>
              
              <Grid item xs={12} md={2}>
                <FormControl fullWidth>
                  <InputLabel>Year</InputLabel>
                  <Select
                    value={disbursal.disbursalYear}
                    onChange={(e) => handleUpdateDisbursal(disbursal.id, 'disbursalYear', e.target.value)}
                    label="Year"
                  >
                    {years.map(year => (
                      <MenuItem key={year} value={year}>{year}</MenuItem>
                    ))}
                  </Select>
                </FormControl>
              </Grid>

              <Grid item xs={12} md={2}>
                <FormControl fullWidth>
                  <InputLabel>Month</InputLabel>
                  <Select
                    value={disbursal.disbursalMonth}
                    onChange={(e) => handleUpdateDisbursal(disbursal.id, 'disbursalMonth', e.target.value)}
                    label="Month"
                  >
                    {months.map((month, idx) => (
                      <MenuItem key={idx + 1} value={idx + 1}>{month}</MenuItem>
                    ))}
                  </Select>
                </FormControl>
              </Grid>

              <Grid item xs={12} md={1}>
                <FormControl fullWidth>
                  <InputLabel>Day</InputLabel>
                  <Select
                    value={disbursal.disbursalDay}
                    onChange={(e) => handleUpdateDisbursal(disbursal.id, 'disbursalDay', e.target.value)}
                    label="Day"
                  >
                    {Array.from({ length: 31 }, (_, i) => i + 1).map(day => (
                      <MenuItem key={day} value={day}>{day}</MenuItem>
                    ))}
                  </Select>
                </FormControl>
              </Grid>

              <Grid item xs={12} md={3}>
                <TextField
                  fullWidth
                  label="Description"
                  value={disbursal.description || ''}
                  onChange={(e) => handleUpdateDisbursal(disbursal.id, 'description', e.target.value)}
                />
              </Grid>

              <Grid item xs={12} md={1}>
                <IconButton
                  onClick={() => handleRemoveDisbursal(disbursal.id)}
                  disabled={disbursalSchedule.length === 1}
                  color="error"
                >
                  <DeleteIcon />
                </IconButton>
              </Grid>
            </Grid>
          </CardContent>
        </Card>
      ))}

      {/* Add Button */}
      <Button
        startIcon={<AddIcon />}
        onClick={handleAddDisbursal}
        variant="outlined"
        sx={{ mt: 1 }}
      >
        Add Disbursal
      </Button>

      {/* Validation Messages */}
      {totalDisbursed > totalPrincipal && (
        <Typography color="error" variant="body2" sx={{ mt: 1 }}>
          Warning: Total disbursed amount exceeds principal amount
        </Typography>
      )}
      {totalDisbursed < totalPrincipal && (
        <Typography color="warning.main" variant="body2" sx={{ mt: 1 }}>
          Note: ₹{remainingAmount.toLocaleString()} will remain undisbursed
        </Typography>
      )}
    </Box>
  );
};

export default DisbursalScheduleManager;

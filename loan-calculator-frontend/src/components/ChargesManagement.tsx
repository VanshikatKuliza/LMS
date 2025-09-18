import React, { useState } from 'react';
import {
  Card,
  CardContent,
  Typography,
  Grid,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Button,
  Box,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  IconButton,
  Chip,
  InputAdornment,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
} from '@mui/material';
import { Delete as DeleteIcon, Add as AddIcon } from '@mui/icons-material';
import { useDispatch, useSelector } from 'react-redux';
import { RootState, AppDispatch } from '../store/store';
import { addCharge, removeCharge, updateChargeStatus } from '../store/loanSlice';
import { Charge } from '../types/loan';

const ChargesManagement: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();
  const { charges } = useSelector((state: RootState) => state.loan);
  
  const [open, setOpen] = useState(false);
  const [newCharge, setNewCharge] = useState({
    name: '',
    type: 'UPFRONT' as 'UPFRONT' | 'WITH_EMI',
    amount: 0,
  });

  const handleAddCharge = () => {
    if (newCharge.name && newCharge.amount > 0) {
      const charge: Charge = {
        id: Date.now().toString(),
        name: newCharge.name,
        type: newCharge.type,
        amount: newCharge.amount,
        status: 'NOT_PAID',
      };
      dispatch(addCharge(charge));
      setNewCharge({ name: '', type: 'UPFRONT', amount: 0 });
      setOpen(false);
    }
  };

  const handleRemoveCharge = (id: string) => {
    dispatch(removeCharge(id));
  };

  const handleStatusToggle = (id: string, currentStatus: 'PAID' | 'NOT_PAID') => {
    const newStatus = currentStatus === 'PAID' ? 'NOT_PAID' : 'PAID';
    dispatch(updateChargeStatus({ id, status: newStatus }));
  };

  const totalCharges = charges.reduce((sum, charge) => sum + charge.amount, 0);
  const upfrontCharges = charges.filter(c => c.type === 'UPFRONT').reduce((sum, charge) => sum + charge.amount, 0);
  const emiCharges = charges.filter(c => c.type === 'WITH_EMI').reduce((sum, charge) => sum + charge.amount, 0);

  return (
    <Card>
      <CardContent>
        <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
          <Typography variant="h5">
            Charges Management
          </Typography>
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            onClick={() => setOpen(true)}
          >
            Add Charge
          </Button>
        </Box>

        {/* Summary Cards */}
        <Grid container spacing={2} mb={3}>
          <Grid item xs={12} md={4}>
            <Paper sx={{ p: 2, textAlign: 'center' }}>
              <Typography variant="h6" color="primary">
                ₹{totalCharges.toLocaleString()}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Total Charges
              </Typography>
            </Paper>
          </Grid>
          <Grid item xs={12} md={4}>
            <Paper sx={{ p: 2, textAlign: 'center' }}>
              <Typography variant="h6" color="warning.main">
                ₹{upfrontCharges.toLocaleString()}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Upfront Charges
              </Typography>
            </Paper>
          </Grid>
          <Grid item xs={12} md={4}>
            <Paper sx={{ p: 2, textAlign: 'center' }}>
              <Typography variant="h6" color="info.main">
                ₹{emiCharges.toLocaleString()}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                With EMI Charges
              </Typography>
            </Paper>
          </Grid>
        </Grid>

        {/* Charges Table */}
        <TableContainer component={Paper}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Charge Name</TableCell>
                <TableCell>Type</TableCell>
                <TableCell align="right">Amount</TableCell>
                <TableCell>Status</TableCell>
                <TableCell align="center">Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {charges.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={5} align="center">
                    <Typography color="text.secondary">
                      No charges added yet
                    </Typography>
                  </TableCell>
                </TableRow>
              ) : (
                charges.map((charge) => (
                  <TableRow key={charge.id}>
                    <TableCell>{charge.name}</TableCell>
                    <TableCell>
                      <Chip
                        label={charge.type === 'UPFRONT' ? 'Upfront' : 'With EMI'}
                        color={charge.type === 'UPFRONT' ? 'warning' : 'info'}
                        size="small"
                      />
                    </TableCell>
                    <TableCell align="right">
                      ₹{charge.amount.toLocaleString()}
                    </TableCell>
                    <TableCell>
                      <Chip
                        label={charge.status === 'PAID' ? 'Paid' : 'Not Paid'}
                        color={charge.status === 'PAID' ? 'success' : 'default'}
                        size="small"
                        onClick={() => handleStatusToggle(charge.id, charge.status)}
                        clickable
                      />
                    </TableCell>
                    <TableCell align="center">
                      <IconButton
                        color="error"
                        onClick={() => handleRemoveCharge(charge.id)}
                      >
                        <DeleteIcon />
                      </IconButton>
                    </TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </TableContainer>

        {/* Add Charge Dialog */}
        <Dialog open={open} onClose={() => setOpen(false)} maxWidth="sm" fullWidth>
          <DialogTitle>Add New Charge</DialogTitle>
          <DialogContent>
            <Grid container spacing={2} sx={{ mt: 1 }}>
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Charge Name"
                  value={newCharge.name}
                  onChange={(e) => setNewCharge({ ...newCharge, name: e.target.value })}
                  placeholder="e.g., Processing Fee, Insurance Fee"
                />
              </Grid>
              <Grid item xs={12}>
                <FormControl fullWidth>
                  <InputLabel>Charge Type</InputLabel>
                  <Select
                    value={newCharge.type}
                    onChange={(e) => setNewCharge({ ...newCharge, type: e.target.value as 'UPFRONT' | 'WITH_EMI' })}
                    label="Charge Type"
                  >
                    <MenuItem value="UPFRONT">Upfront Payment</MenuItem>
                    <MenuItem value="WITH_EMI">With EMI</MenuItem>
                  </Select>
                </FormControl>
              </Grid>
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Amount"
                  type="number"
                  value={newCharge.amount}
                  onChange={(e) => setNewCharge({ ...newCharge, amount: Number(e.target.value) })}
                  InputProps={{
                    startAdornment: <InputAdornment position="start">₹</InputAdornment>,
                  }}
                />
              </Grid>
            </Grid>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setOpen(false)}>Cancel</Button>
            <Button onClick={handleAddCharge} variant="contained">
              Add Charge
            </Button>
          </DialogActions>
        </Dialog>
      </CardContent>
    </Card>
  );
};

export default ChargesManagement;

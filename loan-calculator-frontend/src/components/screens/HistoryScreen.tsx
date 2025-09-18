import React, { useState, useEffect } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Button,
  Grid,
  Alert,
  CircularProgress,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem
} from '@mui/material';
import {
  History,
  Refresh,
  FilterList
} from '@mui/icons-material';
import EventTimeline from '../shared/EventTimeline';

interface EventHistory {
  eventId: string;
  eventType: string;
  eventDate: string; // Mapped from changeDate
  description: string; // Mapped from eventDescription
  oldValues?: any; // Mapped from oldValue
  newValues?: any; // Mapped from newValue
  createdBy: string; // Mapped from changedBy
}

interface HistoryScreenProps {
  selectedLoan: any;
  onLoanSelect: (loan: any) => void;
  customerId: string;
}

const HistoryScreen: React.FC<HistoryScreenProps> = ({
  selectedLoan
}) => {
  const [events, setEvents] = useState<EventHistory[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [filterType, setFilterType] = useState('ALL');
  const [dateFrom, setDateFrom] = useState('');
  const [dateTo, setDateTo] = useState('');

  useEffect(() => {
    if (selectedLoan) {
      fetchEventHistory();
    }
  }, [selectedLoan]);

  const fetchEventHistory = async () => {
    if (!selectedLoan) return;

    setLoading(true);
    setError(null);

    try {
      const response = await fetch(`/api/v2/loan/${selectedLoan.loanId}/history`);
      if (!response.ok) {
        throw new Error('Failed to fetch event history');
      }

      const data = await response.json();
      // Map backend response to frontend interface
      const mappedEvents = Array.isArray(data) ? data.map((event: any) => ({
        eventId: event.eventId,
        eventType: event.eventType,
        eventDate: event.changeDate, // Map changeDate to eventDate
        description: event.eventDescription,
        oldValues: event.oldValue,
        newValues: event.newValue,
        createdBy: event.changedBy // Map changedBy to createdBy
      })) : [];
      setEvents(mappedEvents);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to fetch event history');
      setEvents([]);
    } finally {
      setLoading(false);
    }
  };


  const filteredEvents = events.filter(event => {
    // Filter by event type
    if (filterType !== 'ALL' && !event.eventType.toLowerCase().includes(filterType.toLowerCase())) {
      return false;
    }

    // Filter by date range
    const eventDate = new Date(event.eventDate);
    if (dateFrom && eventDate < new Date(dateFrom)) {
      return false;
    }
    if (dateTo && eventDate > new Date(dateTo)) {
      return false;
    }

    return true;
  });

  return (
    <Box>
      <Typography variant="h4" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
        <History />
        Loan Event History
      </Typography>

      {/* Loan Info */}
      {selectedLoan && (
        <Card sx={{ mb: 3 }}>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Event History for Loan: {selectedLoan.loanId}
            </Typography>
            <Grid container spacing={2}>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Total Events</Typography>
                <Typography variant="h6">{events.length}</Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Filtered Events</Typography>
                <Typography variant="h6">{filteredEvents.length}</Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Latest Event</Typography>
                <Typography variant="h6">
                  {events.length > 0 ? 
                    new Date(events[0].eventDate).toLocaleDateString() : 
                    'N/A'
                  }
                </Typography>
              </Grid>
              <Grid item xs={6} md={3}>
                <Typography variant="body2" color="text.secondary">Status</Typography>
                <Typography variant="h6">{selectedLoan.status}</Typography>
              </Grid>
            </Grid>
          </CardContent>
        </Card>
      )}

      {/* Error Alert */}
      {error && (
        <Alert severity="error" sx={{ mb: 3 }} onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      {/* Filters */}
      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
            <FilterList />
            Filters
          </Typography>
          <Grid container spacing={2} alignItems="center">
            <Grid item xs={12} md={3}>
              <FormControl fullWidth>
                <InputLabel>Event Type</InputLabel>
                <Select
                  value={filterType}
                  onChange={(e) => setFilterType(e.target.value)}
                >
                  <MenuItem value="ALL">All Events</MenuItem>
                  <MenuItem value="LOAN">Loan Events</MenuItem>
                  <MenuItem value="DISBURSEMENT">Disbursements</MenuItem>
                  <MenuItem value="RATE">Rate Changes</MenuItem>
                  <MenuItem value="CHARGE">Charges</MenuItem>
                  <MenuItem value="STATUS">Status Changes</MenuItem>
                </Select>
              </FormControl>
            </Grid>
            <Grid item xs={12} md={3}>
              <TextField
                fullWidth
                label="From Date"
                type="date"
                value={dateFrom}
                onChange={(e) => setDateFrom(e.target.value)}
                InputLabelProps={{ shrink: true }}
              />
            </Grid>
            <Grid item xs={12} md={3}>
              <TextField
                fullWidth
                label="To Date"
                type="date"
                value={dateTo}
                onChange={(e) => setDateTo(e.target.value)}
                InputLabelProps={{ shrink: true }}
              />
            </Grid>
            <Grid item xs={12} md={3}>
              <Button
                fullWidth
                variant="outlined"
                startIcon={<Refresh />}
                onClick={fetchEventHistory}
                disabled={!selectedLoan || loading}
              >
                Refresh
              </Button>
            </Grid>
          </Grid>
        </CardContent>
      </Card>

      {/* Event Timeline */}
      <Card>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Event Timeline ({filteredEvents.length})
          </Typography>
          
          <EventTimeline events={filteredEvents} loading={loading} />
        </CardContent>
      </Card>
    </Box>
  );
};

export default HistoryScreen;

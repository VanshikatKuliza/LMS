import React from 'react';
import {
  Box,
  Typography,
  Chip,
  List,
  ListItem,
  ListItemIcon,
  Divider
} from '@mui/material';
import {
  History,
  AccountBalance,
  AccountBalanceWallet,
  TrendingUp,
  Receipt,
  Settings
} from '@mui/icons-material';

interface EventHistory {
  eventId: string;
  eventType: string;
  eventDate: string;
  description: string;
  oldValues?: any;
  newValues?: any;
  createdBy: string;
}

interface EventTimelineProps {
  events: EventHistory[];
  loading?: boolean;
}

const EventTimeline: React.FC<EventTimelineProps> = ({ events, loading = false }) => {
  const getEventIcon = (eventType: string) => {
    switch (eventType.toLowerCase()) {
      case 'loansanction':
      case 'loan_created':
        return <AccountBalance />;
      case 'disbursement':
      case 'disbursement_added':
        return <AccountBalanceWallet />;
      case 'ratechange':
      case 'rate_change':
        return <TrendingUp />;
      case 'chargeadded':
      case 'charge_added':
        return <Receipt />;
      case 'loanstatuschange':
      case 'status_change':
        return <Settings />;
      default:
        return <History />;
    }
  };

  const getEventColor = (eventType: string) => {
    switch (eventType.toLowerCase()) {
      case 'loansanction':
      case 'loan_created':
        return 'primary';
      case 'disbursement':
      case 'disbursement_added':
        return 'success';
      case 'ratechange':
      case 'rate_change':
        return 'warning';
      case 'chargeadded':
      case 'charge_added':
        return 'error';
      case 'loanstatuschange':
      case 'status_change':
        return 'info';
      default:
        return 'grey';
    }
  };

  const formatEventData = (data: any) => {
    if (!data) return 'N/A';
    if (typeof data === 'string') return data;
    return JSON.stringify(data, null, 2);
  };

  const formatCurrencyValue = (value: any, eventType: string) => {
    if (!value) return 'N/A';
    
    const numValue = parseFloat(value.toString());
    if (isNaN(numValue)) return value.toString();
    
    // Format based on event type
    switch (eventType.toLowerCase()) {
      case 'disbursement':
      case 'charge_added':
        return `₹${numValue.toLocaleString('en-IN')}`;
      case 'rate_change':
        return `${numValue}%`;
      default:
        return value.toString();
    }
  };

  if (events.length === 0) {
    return (
      <Box sx={{ textAlign: 'center', py: 6 }}>
        <History sx={{ fontSize: 64, color: 'text.secondary', mb: 2 }} />
        <Typography variant="h6" gutterBottom>
          No Events Found
        </Typography>
        <Typography color="text.secondary">
          Event history will appear here as loan activities occur.
        </Typography>
      </Box>
    );
  }

  return (
    <List>
      {events.map((event, index) => (
        <React.Fragment key={event.eventId}>
          <ListItem alignItems="flex-start">
            <ListItemIcon>
              <Box sx={{ 
                bgcolor: `${getEventColor(event.eventType)}.main`, 
                color: 'white', 
                borderRadius: '50%', 
                p: 1, 
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center'
              }}>
                {getEventIcon(event.eventType)}
              </Box>
            </ListItemIcon>
            <Box sx={{ flex: 1, minWidth: 0 }}>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 1 }}>
                <Box>
                  <Typography variant="h6" component="div">
                    {event.eventType.replace('_', ' ').replace(/\b\w/g, l => l.toUpperCase())}
                  </Typography>
                  <Typography variant="body2" color="text.secondary" component="div">
                    {new Date(event.eventDate).toLocaleString()}
                  </Typography>
                </Box>
                <Chip 
                  label={event.eventType} 
                  size="small" 
                  color={getEventColor(event.eventType) as any}
                  variant="outlined"
                />
              </Box>
              
              <Typography variant="body1" component="div" sx={{ mb: 1 }}>
                {event.description}
              </Typography>

              {(event.oldValues || event.newValues) && (
                <Box sx={{ mt: 1 }}>
                  {event.oldValues && (
                    <Box sx={{ mb: 1 }}>
                      <Typography variant="subtitle2" color="text.secondary" component="div">
                        Previous Values:
                      </Typography>
                      <Box sx={{ p: 1, bgcolor: 'grey.50', fontFamily: 'monospace', fontSize: '0.75rem', border: '1px solid', borderColor: 'grey.300', borderRadius: 1 }}>
                        {formatEventData(event.oldValues)}
                      </Box>
                    </Box>
                  )}
                  {event.newValues && (
                    <Box sx={{ mb: 1 }}>
                      <Typography variant="subtitle2" color="text.secondary" component="div">
                        New Values:
                      </Typography>
                      <Box sx={{ p: 1, bgcolor: 'grey.50', fontFamily: 'monospace', fontSize: '0.75rem', border: '1px solid', borderColor: 'grey.300', borderRadius: 1 }}>
                        {formatCurrencyValue(event.newValues, event.eventType)}
                      </Box>
                    </Box>
                  )}
                </Box>
              )}

              <Typography variant="body2" color="text.secondary" component="div" sx={{ mt: 1 }}>
                Created by: {event.createdBy}
              </Typography>
            </Box>
          </ListItem>
          {index < events.length - 1 && <Divider />}
        </React.Fragment>
      ))}
    </List>
  );
};

export default EventTimeline;

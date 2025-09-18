import React, { useState, useEffect } from 'react';
import {
  Container,
  Typography,
  Paper,
  Box,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Button,
  CircularProgress,
  Alert,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  List,
  ListItem,
  ListItemText,
  Chip,
  Grid,
  Card,
  CardContent,
  CardActions,
  Divider,
  IconButton,
  Tooltip,
  Stack,
  Select,
  MenuItem,
  FormControl,
  InputLabel
} from '@mui/material';
import {
  Download as DownloadIcon,
  Visibility as VisibilityIcon,
  Refresh as RefreshIcon,
  PictureAsPdf as PdfIcon,
  History as HistoryIcon,
  Add as AddIcon,
  GetApp as GetAppIcon
} from '@mui/icons-material';

interface KFSDocument {
  kfsId: number;
  loanId: string;
  version: number;
  triggerEvent: 'INITIAL_SANCTION' | 'DISBURSEMENT_CHANGE' | 'RATE_CHANGE' | 'MANUAL_GENERATION';
  generatedDate: string;
  fileName: string;
  fileSize: number;
  createdBy: string;
  description: string;
}

interface KFSStats {
  loanId: string;
  totalVersions: number;
  latestVersion?: number;
  lastGenerated?: string;
  lastTrigger?: string;
}

interface LoanData {
  loanId: string;
  customer: {
    customerId: string;
    name: string;
  };
  sanctionAmount: number;
  sanctionedDate: string;
  tenureMonths: number;
  loanType: string;
  compoundingFrequency: string;
  disbursements: Array<{
    disbursedAmount: number;
    disbursementDate: string;
    mode: string;
  }>;
  ratePhases: Array<{
    effectiveFrom: string;
    finalRate: number;
    benchmark: string;
    benchmarkRate: number;
    spread: number;
  }>;
}

interface KFSScreenProps {
  selectedLoan: any;
  onLoanSelect: any;
  customerId: any;
}

const KFSScreen: React.FC<KFSScreenProps> = ({ selectedLoan, onLoanSelect, customerId }) => {
  const [kfsDocuments, setKfsDocuments] = useState<KFSDocument[]>([]);
  const [kfsStats, setKfsStats] = useState<KFSStats | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [pdfPreviewOpen, setPdfPreviewOpen] = useState(false);
  const [selectedKfsId, setSelectedKfsId] = useState<number | null>(null);
  const [pdfContent, setPdfContent] = useState<string | null>(null);
  const [versionHistoryOpen, setVersionHistoryOpen] = useState(false);
  const [selectedVersion, setSelectedVersion] = useState<number | null>(null);
  const [generating, setGenerating] = useState(false);

  // Fetch KFS documents and stats when loan is selected
  useEffect(() => {
    if (selectedLoan?.loanId) {
      fetchKFSData();
    }
  }, [selectedLoan]);

  const fetchKFSData = async () => {
    if (!selectedLoan?.loanId) return;
    
    setLoading(true);
    setError(null);
    
    try {
      // Fetch KFS versions
      const versionsResponse = await fetch(`/api/v2/kfs/loan/${selectedLoan.loanId}/versions`);
      if (versionsResponse.ok) {
        const versionsData = await versionsResponse.json();
        setKfsDocuments(versionsData.versions || []);
      }
      
      // Fetch KFS stats
      const statsResponse = await fetch(`/api/v2/kfs/loan/${selectedLoan.loanId}/stats`);
      if (statsResponse.ok) {
        const statsData = await statsResponse.json();
        setKfsStats(statsData);
      }
    } catch (err) {
      setError('Failed to fetch KFS data');
      console.error('KFS fetch error:', err);
    } finally {
      setLoading(false);
    }
  };

  const generateKFS = async () => {
    if (!selectedLoan?.loanId) return;
    
    setGenerating(true);
    try {
      const response = await fetch(`/api/v2/kfs/loan/${selectedLoan.loanId}/generate`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ createdBy: 'USER' })
      });
      
      if (response.ok) {
        await fetchKFSData(); // Refresh data
        setError(null);
      } else {
        const errorData = await response.json();
        setError(errorData.message || 'Failed to generate KFS');
      }
    } catch (err) {
      setError('Failed to generate KFS');
      console.error('KFS generation error:', err);
    } finally {
      setGenerating(false);
    }
  };

  const previewKFS = async (kfsId: number) => {
    setLoading(true);
    try {
      // Use the download endpoint to get the specific version's PDF content
      const response = await fetch(`/api/v2/kfs/download/${kfsId}`);
      if (response.ok) {
        const blob = await response.blob();
        const pdfUrl = URL.createObjectURL(blob);
        setPdfContent(pdfUrl);
        setSelectedKfsId(kfsId);
        setPdfPreviewOpen(true);
      } else {
        setError('Failed to load PDF preview');
      }
    } catch (err) {
      setError('Failed to load PDF preview');
      console.error('PDF preview error:', err);
    } finally {
      setLoading(false);
    }
  };

  const downloadKFS = async (kfsId: number, fileName: string) => {
    try {
      const response = await fetch(`/api/v2/kfs/download/${kfsId}`);
      if (response.ok) {
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileName;
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
      } else {
        setError('Failed to download KFS');
      }
    } catch (err) {
      setError('Failed to download KFS');
      console.error('KFS download error:', err);
    }
  };

  const downloadLatestKFS = async () => {
    if (!selectedLoan?.loanId) return;
    
    try {
      const response = await fetch(`/api/v2/kfs/loan/${selectedLoan.loanId}/download/latest`);
      if (response.ok) {
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `KFS_${selectedLoan.loanId}_Latest.pdf`;
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
      } else {
        setError('Failed to download latest KFS');
      }
    } catch (err) {
      setError('Failed to download latest KFS');
      console.error('Latest KFS download error:', err);
    }
  };

  const getTriggerEventColor = (event: string) => {
    switch (event) {
      case 'INITIAL_SANCTION': return 'primary';
      case 'DISBURSEMENT_CHANGE': return 'warning';
      case 'RATE_CHANGE': return 'info';
      case 'MANUAL_GENERATION': return 'secondary';
      default: return 'default';
    }
  };

  const getTriggerEventLabel = (event: string) => {
    switch (event) {
      case 'INITIAL_SANCTION': return 'Initial Sanction';
      case 'DISBURSEMENT_CHANGE': return 'Disbursement Change';
      case 'RATE_CHANGE': return 'Rate Change';
      case 'MANUAL_GENERATION': return 'Manual Generation';
      default: return event;
    }
  };

  if (!selectedLoan) {
    return (
      <Container maxWidth="lg">
        <Typography variant="h4" gutterBottom>
          Key Fact Sheet (KFS)
        </Typography>
        <Alert severity="info">
          Please select a loan to view and manage KFS documents.
        </Alert>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg">
      <Box sx={{ mb: 3 }}>
        <Typography variant="h4" gutterBottom>
          Key Fact Sheet (KFS)
        </Typography>
        
        {/* Loan Information Header */}
        <Paper sx={{ p: 3, mb: 3 }}>
          <Grid container spacing={2} alignItems="center">
            <Grid item xs={12} md={8}>
              <Typography variant="h6" gutterBottom>
                Loan: {selectedLoan.loanId}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Customer: {selectedLoan.customerId} | 
                Amount: ₹{selectedLoan.sanctionAmount?.toLocaleString()} | 
                Tenure: {selectedLoan.tenureMonths} months
              </Typography>
            </Grid>
            <Grid item xs={12} md={4}>
              <Stack direction="row" spacing={1} justifyContent="flex-end">
                <Button
                  variant="contained"
                  startIcon={generating ? <CircularProgress size={16} /> : <AddIcon />}
                  onClick={generateKFS}
                  disabled={generating}
                >
                  {generating ? 'Generating...' : 'Generate KFS'}
                </Button>
                <Button
                  variant="outlined"
                  startIcon={<RefreshIcon />}
                  onClick={fetchKFSData}
                  disabled={loading}
                >
                  Refresh
                </Button>
              </Stack>
            </Grid>
          </Grid>
        </Paper>

        {error && (
          <Alert severity="error" sx={{ mb: 3 }} onClose={() => setError(null)}>
            {error}
          </Alert>
        )}

        {/* KFS Statistics */}
        {kfsStats && (
          <Grid container spacing={3} sx={{ mb: 3 }}>
            <Grid item xs={12} md={3}>
              <Card>
                <CardContent>
                  <Typography color="textSecondary" gutterBottom>
                    Total Versions
                  </Typography>
                  <Typography variant="h4">
                    {kfsStats.totalVersions}
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
            <Grid item xs={12} md={3}>
              <Card>
                <CardContent>
                  <Typography color="textSecondary" gutterBottom>
                    Latest Version
                  </Typography>
                  <Typography variant="h4">
                    {kfsStats.latestVersion || 'N/A'}
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
            <Grid item xs={12} md={3}>
              <Card>
                <CardContent>
                  <Typography color="textSecondary" gutterBottom>
                    Last Generated
                  </Typography>
                  <Typography variant="body1">
                    {kfsStats.lastGenerated ? new Date(kfsStats.lastGenerated).toLocaleDateString() : 'N/A'}
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
            <Grid item xs={12} md={3}>
              <Card>
                <CardContent>
                  <Typography color="textSecondary" gutterBottom>
                    Last Trigger
                  </Typography>
                  <Typography variant="body1">
                    {kfsStats.lastTrigger ? getTriggerEventLabel(kfsStats.lastTrigger) : 'N/A'}
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
          </Grid>
        )}

        {/* Latest KFS Preview */}
        {kfsDocuments.length > 0 && (
          <Paper sx={{ p: 3, mb: 3 }}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
              <Typography variant="h6">
                Latest KFS (Version {kfsDocuments[0]?.version})
              </Typography>
              <Stack direction="row" spacing={1}>
                <Button
                  variant="outlined"
                  startIcon={<VisibilityIcon />}
                  onClick={() => previewKFS(kfsDocuments[0].kfsId)}
                >
                  Preview
                </Button>
                <Button
                  variant="contained"
                  startIcon={<DownloadIcon />}
                  onClick={downloadLatestKFS}
                >
                  Download
                </Button>
                <Button
                  variant="outlined"
                  startIcon={<HistoryIcon />}
                  onClick={() => setVersionHistoryOpen(true)}
                >
                  Version History
                </Button>
              </Stack>
            </Box>
            
            {kfsDocuments[0] && (
              <Box>
                <Grid container spacing={2}>
                  <Grid item xs={12} md={6}>
                    <Typography variant="body2" color="text.secondary">
                      <strong>Generated:</strong> {new Date(kfsDocuments[0].generatedDate).toLocaleString()}
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                      <strong>File:</strong> {kfsDocuments[0].fileName}
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                      <strong>Size:</strong> {(kfsDocuments[0].fileSize / 1024).toFixed(1)} KB
                    </Typography>
                  </Grid>
                  <Grid item xs={12} md={6}>
                    <Typography variant="body2" color="text.secondary">
                      <strong>Created By:</strong> {kfsDocuments[0].createdBy}
                    </Typography>
                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                      <Typography variant="body2" color="text.secondary">
                        <strong>Trigger:</strong>
                      </Typography>
                      <Chip 
                        label={getTriggerEventLabel(kfsDocuments[0].triggerEvent)} 
                        color={getTriggerEventColor(kfsDocuments[0].triggerEvent) as any}
                        size="small"
                      />
                    </Box>
                    <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                      {kfsDocuments[0].description}
                    </Typography>
                  </Grid>
                </Grid>
              </Box>
            )}
          </Paper>
        )}

        {/* No KFS Message */}
        {!loading && kfsDocuments.length === 0 && (
          <Paper sx={{ p: 4, textAlign: 'center' }}>
            <PdfIcon sx={{ fontSize: 64, color: 'text.secondary', mb: 2 }} />
            <Typography variant="h6" gutterBottom>
              No KFS Documents Found
            </Typography>
            <Typography color="text.secondary" sx={{ mb: 3 }}>
              Generate your first Key Fact Sheet for this loan.
            </Typography>
            <Button
              variant="contained"
              startIcon={<AddIcon />}
              onClick={generateKFS}
              disabled={generating}
            >
              Generate Initial KFS
            </Button>
          </Paper>
        )}

        {loading && (
          <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
            <CircularProgress />
          </Box>
        )}
      </Box>

      {/* PDF Preview Dialog */}
      <Dialog
        open={pdfPreviewOpen}
        onClose={() => {
          setPdfPreviewOpen(false);
          if (pdfContent) {
            URL.revokeObjectURL(pdfContent);
            setPdfContent(null);
          }
        }}
        maxWidth="lg"
        fullWidth
      >
        <DialogTitle>
          KFS Preview - Version {kfsDocuments.find(doc => doc.kfsId === selectedKfsId)?.version}
        </DialogTitle>
        <DialogContent>
          {pdfContent ? (
            <Box sx={{ width: '100%', height: '600px' }}>
              <iframe
                src={pdfContent}
                width="100%"
                height="100%"
                style={{ border: 'none' }}
                title="KFS Preview"
              />
            </Box>
          ) : (
            <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
              <CircularProgress />
            </Box>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => {
            setPdfPreviewOpen(false);
            if (pdfContent) {
              URL.revokeObjectURL(pdfContent);
              setPdfContent(null);
            }
          }}>Close</Button>
          {selectedKfsId && (
            <Button
              variant="contained"
              startIcon={<DownloadIcon />}
              onClick={() => {
                const doc = kfsDocuments.find(d => d.kfsId === selectedKfsId);
                if (doc) downloadKFS(doc.kfsId, doc.fileName);
              }}
            >
              Download
            </Button>
          )}
        </DialogActions>
      </Dialog>

      {/* Version History Dialog */}
      <Dialog
        open={versionHistoryOpen}
        onClose={() => setVersionHistoryOpen(false)}
        maxWidth="md"
        fullWidth
      >
        <DialogTitle>KFS Version History</DialogTitle>
        <DialogContent>
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Version</TableCell>
                  <TableCell>Trigger Event</TableCell>
                  <TableCell>Generated Date</TableCell>
                  <TableCell>Created By</TableCell>
                  <TableCell>File Size</TableCell>
                  <TableCell>Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {kfsDocuments.map((doc) => (
                  <TableRow key={doc.kfsId}>
                    <TableCell>
                      <Typography variant="body2" fontWeight="bold">
                        v{doc.version}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Chip 
                        label={getTriggerEventLabel(doc.triggerEvent)} 
                        color={getTriggerEventColor(doc.triggerEvent) as any}
                        size="small"
                      />
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2">
                        {new Date(doc.generatedDate).toLocaleString()}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2">
                        {doc.createdBy}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2">
                        {(doc.fileSize / 1024).toFixed(1)} KB
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Stack direction="row" spacing={1}>
                        <Tooltip title="Preview">
                          <IconButton
                            size="small"
                            onClick={() => previewKFS(doc.kfsId)}
                          >
                            <VisibilityIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                        <Tooltip title="Download">
                          <IconButton
                            size="small"
                            onClick={() => downloadKFS(doc.kfsId, doc.fileName)}
                          >
                            <GetAppIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                      </Stack>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setVersionHistoryOpen(false)}>Close</Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
};

export default KFSScreen;

# EMI Loan Calculator Frontend

A modern React + TypeScript frontend application for calculating EMI loans with comprehensive features including charges management, rate changes, and detailed amortization schedules.

## Features

- **Loan Setup Form**: Configure principal, tenure, start date, loan type, benchmark rates, and spreads
- **Dynamic Rate Calculation**: Automatic effective interest rate calculation (benchmark + spread)
- **Charges Management**: Add and manage upfront and EMI-based charges
- **Rate Changes**: Update benchmark rates with automatic recalculation
- **Amortization Schedule**: Paginated table showing monthly payment breakdown
- **Loan Summary**: Comprehensive cost analysis including charges and key metrics
- **Real-time API Integration**: Connects to Spring Boot backend for calculations
- **Material UI**: Modern, responsive design with loading states and error handling

## Technology Stack

- **React 18** with TypeScript
- **Material UI** for components and theming
- **Redux Toolkit** for state management
- **Axios** for API communication
- **React Scripts** for development and building

## Prerequisites

- Node.js 16+ and npm
- Backend API running on `http://localhost:8080`

## Installation & Setup

1. Install dependencies:
```bash
npm install
```

2. Start the development server:
```bash
npm start
```

3. Build for production:
```bash
npm run build
```

## Project Structure

```
src/
├── components/           # React components
│   ├── LoanSetupForm.tsx        # Main loan configuration form
│   ├── ChargesManagement.tsx    # Charges CRUD interface
│   ├── RateChanges.tsx          # Rate update functionality
│   ├── AmortizationSchedule.tsx # Payment schedule table
│   └── LoanSummary.tsx          # Comprehensive loan summary
├── store/               # Redux store and slices
│   ├── store.ts         # Store configuration
│   └── loanSlice.ts     # Loan state management
├── services/            # API integration
│   └── api.ts           # Axios API client
├── types/               # TypeScript interfaces
│   └── loan.ts          # Loan-related type definitions
├── App.tsx              # Main application component
└── index.tsx            # Application entry point
```

## API Integration

The frontend integrates with the Spring Boot backend API:

- `POST /api/loan/calculate` - Calculate loan and get loan ID
- `GET /api/loan/{id}/schedule` - Fetch amortization schedule
- `GET /api/loan/{id}/summary` - Get loan summary
- `GET /api/loan/health` - Health check

## Key Features Details

### Loan Setup Form
- Principal amount input with currency formatting
- Tenure selection in months
- Start date configuration (year/month)
- Loan type selection (Fixed Tenure/Fixed EMI)
- Benchmark rate and spread inputs
- Real-time effective rate calculation
- Compounding frequency selection

### Charges Management
- Add upfront and EMI-based charges
- Track payment status (Paid/Not Paid)
- Visual summary of charge totals
- Delete and modify charges
- Integration with total cost calculation

### Rate Changes
- Update benchmark rates dynamically
- Visual rate change indicators
- Automatic loan recalculation
- Impact preview before applying changes

### Amortization Schedule
- Paginated table with customizable rows per page
- Monthly breakdown of payments
- Color-coded interest vs principal
- Export-ready format
- Responsive design for mobile

### Loan Summary
- Comprehensive cost breakdown
- Interest analysis (regular EMI + pre-EMI)
- Charges integration
- Key financial metrics
- Total cost to customer calculation

## State Management

Uses Redux Toolkit for:
- Form data management
- API call states (loading, error, success)
- Loan calculation results
- Charges management
- Rate change tracking

## Error Handling

- API error display with user-friendly messages
- Loading states for all async operations
- Form validation and input constraints
- Network error recovery

## Responsive Design

- Mobile-first approach
- Adaptive grid layouts
- Touch-friendly interactions
- Optimized for tablets and desktops

## Development

### Available Scripts

- `npm start` - Start development server
- `npm run build` - Build for production
- `npm test` - Run tests
- `npm run eject` - Eject from Create React App

### Environment Configuration

The API base URL is configured in `src/services/api.ts`. Update for different environments:

```typescript
const API_BASE_URL = 'http://localhost:8080/api/loan';
```

## Backend Integration

Ensure the Spring Boot backend is running with CORS enabled for frontend requests. The backend should be accessible at `http://localhost:8080`.

## Contributing

1. Follow TypeScript best practices
2. Use Material UI components consistently
3. Maintain Redux patterns for state management
4. Add proper error handling for new features
5. Ensure responsive design for new components

## License

This project is part of the LMS (Loan Management System) suite.

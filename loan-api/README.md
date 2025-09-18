# EMI Loan Calculator REST API

A Spring Boot 3 REST API backend for calculating EMI loans with support for complex loan scenarios including pre-EMI periods, rate phases, moratoriums, and broken period interest.

## Features

- **EMI Loan Calculations**: Support for both Fixed Tenure and Fixed EMI options
- **Complex Loan Scenarios**: Pre-EMI periods, multiple rate phases, moratoriums
- **Broken Period Interest**: Automatic calculation based on disbursement dates
- **REST API**: Clean JSON-based API for frontend integration
- **CORS Support**: Ready for frontend applications (React, Angular, etc.)
- **In-Memory Processing**: No database required - all calculations are in-memory

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Maven**
- **Spring Web**
- **Spring Validation**

## API Endpoints

### 1. Calculate Loan
**POST** `/api/loan/calculate`

Calculate an EMI loan and return a unique loan ID with summary.

### 2. Get Amortization Schedule
**GET** `/api/loan/{id}/schedule`

Retrieve the complete amortization schedule for a calculated loan.

### 3. Get Loan Summary
**GET** `/api/loan/{id}/summary`

Get loan summary including total interest, principal, and APR.

### 4. Health Check
**GET** `/api/loan/health`

API health check endpoint.

## Request/Response Examples

### Calculate Loan Request
```json
{
  "principal": 1000000,
  "tenure": 240,
  "startYear": 2024,
  "startMonth": 1,
  "compoundingFrequency": "DAILY",
  "option": 1,
  "ratePhases": [
    {
      "months": 240,
      "annualRate": 8.5,
      "moratoriumMonths": 0,
      "moratoriumType": 0,
      "partialEMI": 0.0,
      "disbursed": false,
      "disbursedAmount": 0.0,
      "finalDisbursement": false,
      "disbursalDay": 1,
      "disbursalMonth": 1,
      "disbursalYear": 2024
    }
  ]
}
```

### Calculate Loan Response
```json
{
  "loanId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "SUCCESS",
  "message": "Loan calculation completed successfully",
  "summary": {
    "totalPrincipal": 1000000.00,
    "totalInterest": 958465.85,
    "totalAmountPaid": 1958465.85,
    "preEmiInterestPaid": 0.00,
    "regularEmiInterestPaid": 958465.85,
    "balloonPayment": 0.00,
    "apr": 4.79
  }
}
```

### Amortization Schedule Response
```json
[
  {
    "month": "Jan 2024",
    "openingBalance": 1000000.00,
    "interest": 7083.33,
    "principalPayment": 1083.01,
    "emiPayment": 8166.34,
    "closingBalance": 998916.99
  },
  {
    "month": "Feb 2024",
    "openingBalance": 998916.99,
    "interest": 7075.62,
    "principalPayment": 1090.72,
    "emiPayment": 8166.34,
    "closingBalance": 997826.27
  }
]
```

## Complex Loan Scenarios

### Pre-EMI Loan Example
```json
{
  "principal": 1000000,
  "tenure": 240,
  "startYear": 2024,
  "startMonth": 3,
  "option": 1,
  "ratePhases": [
    {
      "months": 2,
      "annualRate": 8.5,
      "disbursed": true,
      "disbursedAmount": 500000,
      "disbursalDay": 15,
      "disbursalMonth": 1,
      "disbursalYear": 2024
    },
    {
      "months": 238,
      "annualRate": 8.5,
      "disbursed": true,
      "disbursedAmount": 500000,
      "finalDisbursement": true
    }
  ]
}
```

### Loan with Moratorium
```json
{
  "principal": 1000000,
  "tenure": 240,
  "startYear": 2024,
  "startMonth": 1,
  "option": 1,
  "ratePhases": [
    {
      "months": 6,
      "annualRate": 8.5,
      "moratoriumMonths": 6,
      "moratoriumType": 1
    },
    {
      "months": 234,
      "annualRate": 8.5
    }
  ]
}
```

## Running the Application

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Build and Run
```bash
cd loan-api
mvn clean install
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

### Test the API
```bash
# Health check
curl http://localhost:8080/api/loan/health

# Calculate a simple loan
curl -X POST http://localhost:8080/api/loan/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "principal": 1000000,
    "tenure": 240,
    "startYear": 2024,
    "startMonth": 1,
    "option": 1,
    "ratePhases": [
      {
        "months": 240,
        "annualRate": 8.5
      }
    ]
  }'
```

## Configuration Options

### Compounding Frequency
- `DAILY` (default)
- `MONTHLY`
- `QUARTERLY`
- `ANNUALLY`

### Loan Options
- `1` - Fixed Tenure (default)
- `2` - Fixed EMI

### Moratorium Types
- `0` - No moratorium
- `1` - Full moratorium (no payments)
- `2` - Partial EMI payments
- `3` - Interest waived

## Error Handling

The API returns appropriate HTTP status codes:
- `200` - Success
- `400` - Bad Request (validation errors)
- `404` - Loan not found
- `500` - Internal server error

Error responses include descriptive messages:
```json
{
  "loanId": null,
  "status": "ERROR",
  "message": "Error calculating loan: Invalid rate phase configuration",
  "summary": null
}
```

## Frontend Integration

This API is designed to be consumed by frontend applications. CORS is configured to allow requests from any origin. For production, update the CORS configuration in `CorsConfig.java` to restrict origins as needed.

## Future Enhancements

- Database persistence for loan calculations
- User authentication and authorization
- Loan comparison features
- Export functionality (PDF, Excel)
- Advanced APR calculations
- Loan modification scenarios

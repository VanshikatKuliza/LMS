-- Create loans table
CREATE TABLE loans (
    loan_id VARCHAR(255) PRIMARY KEY,
    principal DECIMAL(15,2) NOT NULL,
    tenure INTEGER NOT NULL,
    start_year INTEGER NOT NULL,
    start_month INTEGER NOT NULL,
    start_day INTEGER NOT NULL,
    compounding_frequency VARCHAR(20) NOT NULL,
    loan_option INTEGER NOT NULL,
    total_principal DECIMAL(15,2),
    total_interest DECIMAL(15,2),
    total_amount_paid DECIMAL(15,2),
    pre_emi_interest_paid DECIMAL(15,2),
    regular_emi_interest_paid DECIMAL(15,2),
    balloon_payment DECIMAL(15,2),
    total_broken_period_interest DECIMAL(15,2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    status VARCHAR(20) DEFAULT 'CALCULATED'
);

-- Create rate_phases table
CREATE TABLE rate_phases (
    id BIGSERIAL PRIMARY KEY,
    loan_id VARCHAR(255) NOT NULL,
    phase_number INTEGER NOT NULL,
    months INTEGER NOT NULL,
    annual_rate DECIMAL(8,4) NOT NULL,
    moratorium_months INTEGER DEFAULT 0,
    moratorium_type INTEGER DEFAULT 0,
    partial_emi DECIMAL(15,2) DEFAULT 0.0,
    is_disbursed BOOLEAN DEFAULT FALSE,
    disbursed_amount DECIMAL(15,2) DEFAULT 0.0,
    is_final_disbursement BOOLEAN DEFAULT FALSE,
    disbursal_day INTEGER,
    disbursal_month INTEGER,
    disbursal_year INTEGER,
    FOREIGN KEY (loan_id) REFERENCES loans(loan_id) ON DELETE CASCADE
);

-- Create disbursal_schedule table
CREATE TABLE disbursal_schedule (
    id BIGSERIAL PRIMARY KEY,
    loan_id VARCHAR(255) NOT NULL,
    disbursal_id VARCHAR(255) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    disbursal_day INTEGER NOT NULL,
    disbursal_month INTEGER NOT NULL,
    disbursal_year INTEGER NOT NULL,
    description TEXT,
    status VARCHAR(20) DEFAULT 'PENDING',
    FOREIGN KEY (loan_id) REFERENCES loans(loan_id) ON DELETE CASCADE
);

-- Create amortization_entries table
CREATE TABLE amortization_entries (
    id BIGSERIAL PRIMARY KEY,
    loan_id VARCHAR(255) NOT NULL,
    month VARCHAR(20) NOT NULL,
    opening_balance DECIMAL(15,2) NOT NULL,
    interest DECIMAL(15,2) NOT NULL,
    principal_payment DECIMAL(15,2) NOT NULL,
    emi_payment DECIMAL(15,2) NOT NULL,
    closing_balance DECIMAL(15,2) NOT NULL,
    entry_number INTEGER,
    FOREIGN KEY (loan_id) REFERENCES loans(loan_id) ON DELETE CASCADE
);

-- Create indexes for better query performance
CREATE INDEX idx_loans_status ON loans(status);
CREATE INDEX idx_loans_created_at ON loans(created_at);
CREATE INDEX idx_rate_phases_loan_id ON rate_phases(loan_id);
CREATE INDEX idx_rate_phases_phase_number ON rate_phases(loan_id, phase_number);
CREATE INDEX idx_disbursal_schedule_loan_id ON disbursal_schedule(loan_id);
CREATE INDEX idx_disbursal_schedule_status ON disbursal_schedule(status);
CREATE INDEX idx_amortization_entries_loan_id ON amortization_entries(loan_id);
CREATE INDEX idx_amortization_entries_entry_number ON amortization_entries(loan_id, entry_number);

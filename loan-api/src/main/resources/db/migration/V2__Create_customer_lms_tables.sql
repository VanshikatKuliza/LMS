-- Customer-centric LMS Database Schema
-- This migration creates tables for the customer-centric loan management system

-- Create customers table
CREATE TABLE IF NOT EXISTS customers (
    customer_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15),
    address TEXT,
    pan_number VARCHAR(10),
    aadhar_number VARCHAR(12),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);

-- Create loan table (customer-centric version)
CREATE TABLE IF NOT EXISTS loan (
    loan_id VARCHAR(20) PRIMARY KEY,
    customer_id VARCHAR(20) NOT NULL,
    sanction_amount DECIMAL(15,2) NOT NULL,
    sanctioned_date DATE NOT NULL,
    tenure_months INTEGER NOT NULL,
    loan_type VARCHAR(50) NOT NULL,
    compounding_frequency VARCHAR(20) DEFAULT 'MONTHLY',
    status VARCHAR(20) DEFAULT 'ACTIVE',
    total_disbursed DECIMAL(15,2) DEFAULT 0,
    outstanding_principal DECIMAL(15,2) DEFAULT 0,
    total_interest_paid DECIMAL(15,2) DEFAULT 0,
    total_charges DECIMAL(15,2) DEFAULT 0,
    maturity_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

-- Create disbursements table
CREATE TABLE IF NOT EXISTS disbursements (
    disbursement_id SERIAL PRIMARY KEY,
    loan_id VARCHAR(20) NOT NULL,
    disbursed_amount DECIMAL(15,2) NOT NULL,
    disbursement_date DATE NOT NULL,
    mode VARCHAR(50),
    beneficiary_account VARCHAR(100),
    reference_number VARCHAR(100),
    remarks TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    FOREIGN KEY (loan_id) REFERENCES loan(loan_id)
);

-- Create rate_phases_v2 table
CREATE TABLE IF NOT EXISTS rate_phases_v2 (
    rate_phase_id SERIAL PRIMARY KEY,
    loan_id VARCHAR(20) NOT NULL,
    effective_date DATE NOT NULL,
    benchmark VARCHAR(50),
    benchmark_rate DECIMAL(8,4),
    spread DECIMAL(8,4),
    final_rate DECIMAL(8,4) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    FOREIGN KEY (loan_id) REFERENCES loan(loan_id)
);

-- Create loan_charges table
CREATE TABLE IF NOT EXISTS loan_charges (
    charge_id SERIAL PRIMARY KEY,
    loan_id VARCHAR(20) NOT NULL,
    charge_type VARCHAR(50) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    charge_date DATE NOT NULL,
    due_date DATE,
    tax_amount DECIMAL(15,2) DEFAULT 0,
    is_upfront BOOLEAN DEFAULT FALSE,
    is_paid BOOLEAN DEFAULT FALSE,
    remarks TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    FOREIGN KEY (loan_id) REFERENCES loan(loan_id)
);

-- Create loan_event_history table
CREATE TABLE IF NOT EXISTS loan_event_history (
    event_id SERIAL PRIMARY KEY,
    loan_id VARCHAR(20) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    event_description TEXT,
    event_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    metadata JSONB,
    FOREIGN KEY (loan_id) REFERENCES loan(loan_id)
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_customers_email ON customers(email);
CREATE INDEX IF NOT EXISTS idx_customers_phone ON customers(phone);
CREATE INDEX IF NOT EXISTS idx_customers_name ON customers(name);
CREATE INDEX IF NOT EXISTS idx_loan_customer_id ON loan(customer_id);
CREATE INDEX IF NOT EXISTS idx_loan_status ON loan(status);
CREATE INDEX IF NOT EXISTS idx_disbursements_loan_id ON disbursements(loan_id);
CREATE INDEX IF NOT EXISTS idx_rate_phases_v2_loan_id ON rate_phases_v2(loan_id);
CREATE INDEX IF NOT EXISTS idx_loan_charges_loan_id ON loan_charges(loan_id);
CREATE INDEX IF NOT EXISTS idx_loan_event_history_loan_id ON loan_event_history(loan_id);

-- Create triggers for updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_customers_updated_at BEFORE UPDATE ON customers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_loan_updated_at BEFORE UPDATE ON loan
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

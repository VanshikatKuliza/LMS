-- Add loan_type column to rate_phases table to support Fixed Tenure/Fixed EMI options
ALTER TABLE rate_phases ADD COLUMN loan_type VARCHAR(20) DEFAULT 'FIXED_TENURE';

-- Update existing records to have FIXED_TENURE as default
UPDATE rate_phases SET loan_type = 'FIXED_TENURE' WHERE loan_type IS NULL;

-- Add constraint to ensure only valid values
ALTER TABLE rate_phases ADD CONSTRAINT chk_rate_phases_loan_type 
    CHECK (loan_type IN ('FIXED_TENURE', 'FIXED_EMI'));

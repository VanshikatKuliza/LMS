-- Add moratorium fields to rate_phases table
ALTER TABLE rate_phases 
ADD COLUMN moratorium_months INTEGER DEFAULT 0,
ADD COLUMN moratorium_type INTEGER DEFAULT 0,
ADD COLUMN partial_emi DECIMAL(15,2) DEFAULT 0.00;

-- Update existing records to have default values
UPDATE rate_phases 
SET moratorium_months = 0, 
    moratorium_type = 0, 
    partial_emi = 0.00 
WHERE moratorium_months IS NULL 
   OR moratorium_type IS NULL 
   OR partial_emi IS NULL;

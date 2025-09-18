-- Create KFS documents table for versioning and storage
CREATE TABLE kfs_documents (
    id BIGSERIAL PRIMARY KEY,
    loan_id VARCHAR(50) NOT NULL,
    version_number INTEGER NOT NULL,
    trigger_event VARCHAR(50) NOT NULL,
    generated_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    pdf_content BYTEA NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_size BIGINT,
    created_by VARCHAR(100),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for efficient querying
CREATE INDEX idx_kfs_loan_id ON kfs_documents(loan_id);
CREATE INDEX idx_kfs_loan_version ON kfs_documents(loan_id, version_number);
CREATE INDEX idx_kfs_trigger_event ON kfs_documents(trigger_event);
CREATE INDEX idx_kfs_generated_date ON kfs_documents(generated_date);

-- Create unique constraint to prevent duplicate versions for same loan
CREATE UNIQUE INDEX idx_kfs_unique_version ON kfs_documents(loan_id, version_number);

-- Add foreign key constraint to loans table
ALTER TABLE kfs_documents 
ADD CONSTRAINT fk_kfs_loan 
FOREIGN KEY (loan_id) REFERENCES loans(loan_id) 
ON DELETE CASCADE;

-- Add check constraint for valid trigger events
ALTER TABLE kfs_documents 
ADD CONSTRAINT chk_trigger_event 
CHECK (trigger_event IN ('INITIAL_SANCTION', 'DISBURSEMENT_CHANGE', 'RATE_CHANGE', 'MANUAL_GENERATION'));

-- Add check constraint for positive version numbers
ALTER TABLE kfs_documents 
ADD CONSTRAINT chk_version_positive 
CHECK (version_number > 0);

-- Create trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_kfs_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_kfs_updated_at
    BEFORE UPDATE ON kfs_documents
    FOR EACH ROW
    EXECUTE FUNCTION update_kfs_updated_at();

-- Add comments for documentation
COMMENT ON TABLE kfs_documents IS 'Stores Key Fact Statement (KFS) documents with versioning for loan lifecycle events';
COMMENT ON COLUMN kfs_documents.loan_id IS 'Reference to the loan this KFS belongs to';
COMMENT ON COLUMN kfs_documents.version_number IS 'Sequential version number for KFS documents of the same loan';
COMMENT ON COLUMN kfs_documents.trigger_event IS 'Event that triggered KFS generation (INITIAL_SANCTION, DISBURSEMENT_CHANGE, RATE_CHANGE, MANUAL_GENERATION)';
COMMENT ON COLUMN kfs_documents.pdf_content IS 'Binary content of the generated PDF document';
COMMENT ON COLUMN kfs_documents.file_name IS 'Generated filename for the KFS document';
COMMENT ON COLUMN kfs_documents.description IS 'Human-readable description of why this KFS was generated';

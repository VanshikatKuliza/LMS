-- Database Triggers and Functions for LMS Automatic Update Logic
-- This migration creates all necessary triggers for audit logging and automatic calculations

-- =====================================================
-- LOAN TABLE TRIGGERS
-- =====================================================

-- Function to handle loan events
CREATE OR REPLACE FUNCTION handle_loan_events()
RETURNS TRIGGER AS $$
BEGIN
    -- Handle INSERT (Loan Creation)
    IF TG_OP = 'INSERT' THEN
        INSERT INTO loan_event_history (loan_id, event_type, event_description, created_by, metadata)
        VALUES (
            NEW.loan_id,
            'LoanSanction',
            'Loan sanctioned for amount ' || NEW.sanction_amount,
            NEW.created_by,
            json_build_object(
                'sanction_amount', NEW.sanction_amount,
                'tenure_months', NEW.tenure_months,
                'loan_type', NEW.loan_type,
                'sanctioned_date', NEW.sanctioned_date
            )
        );
        RETURN NEW;
    END IF;
    
    -- Handle UPDATE (Status Changes)
    IF TG_OP = 'UPDATE' THEN
        -- Log status changes
        IF OLD.status != NEW.status THEN
            INSERT INTO loan_event_history (loan_id, event_type, event_description, created_by, metadata)
            VALUES (
                NEW.loan_id,
                'LoanStatusChange',
                'Loan status changed from ' || OLD.status || ' to ' || NEW.status,
                NEW.updated_by,
                json_build_object(
                    'old_status', OLD.status,
                    'new_status', NEW.status,
                    'change_date', NOW()
                )
            );
        END IF;
        
        -- Update the updated_at timestamp
        NEW.updated_at = NOW();
        RETURN NEW;
    END IF;
    
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- Create triggers for loan table
DROP TRIGGER IF EXISTS loan_insert_trigger ON loan;
CREATE TRIGGER loan_insert_trigger
    AFTER INSERT ON loan
    FOR EACH ROW
    EXECUTE FUNCTION handle_loan_events();

DROP TRIGGER IF EXISTS loan_update_trigger ON loan;
CREATE TRIGGER loan_update_trigger
    AFTER UPDATE ON loan
    FOR EACH ROW
    EXECUTE FUNCTION handle_loan_events();

-- =====================================================
-- DISBURSEMENT TABLE TRIGGERS
-- =====================================================

-- Function to handle disbursement events and calculations
CREATE OR REPLACE FUNCTION handle_disbursement_events()
RETURNS TRIGGER AS $$
DECLARE
    total_disbursed DECIMAL(15,2);
BEGIN
    IF TG_OP = 'INSERT' THEN
        -- Calculate total disbursed amount for the loan
        SELECT COALESCE(SUM(disbursed_amount), 0) + NEW.disbursed_amount
        INTO total_disbursed
        FROM disbursements
        WHERE loan_id = NEW.loan_id;
        
        -- Update loan table with new total disbursed
        UPDATE loan
        SET total_disbursed = total_disbursed,
            outstanding_principal = total_disbursed,
            updated_at = NOW()
        WHERE loan_id = NEW.loan_id;
        
        -- Log disbursement event
        INSERT INTO loan_event_history (loan_id, event_type, event_description, created_by, metadata)
        VALUES (
            NEW.loan_id,
            'Disbursement',
            'Disbursement of ' || NEW.disbursed_amount || ' on ' || NEW.disbursement_date,
            NEW.created_by,
            json_build_object(
                'disbursed_amount', NEW.disbursed_amount,
                'disbursement_date', NEW.disbursement_date,
                'mode', NEW.mode,
                'reference_number', NEW.reference_number,
                'total_disbursed_after', total_disbursed
            )
        );
        
        RETURN NEW;
    END IF;
    
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- Create trigger for disbursements table
DROP TRIGGER IF EXISTS disbursement_insert_trigger ON disbursements;
CREATE TRIGGER disbursement_insert_trigger
    AFTER INSERT ON disbursements
    FOR EACH ROW
    EXECUTE FUNCTION handle_disbursement_events();

-- =====================================================
-- RATE PHASE TABLE TRIGGERS
-- =====================================================

-- Function to handle rate phase events
CREATE OR REPLACE FUNCTION handle_rate_phase_events()
RETURNS TRIGGER AS $$
DECLARE
    old_rate_record RECORD;
BEGIN
    IF TG_OP = 'INSERT' THEN
        -- Close previous active rate phase
        UPDATE rate_phases_v2
        SET is_active = FALSE
        WHERE loan_id = NEW.loan_id 
        AND is_active = TRUE 
        AND rate_phase_id != NEW.rate_phase_id;
        
        -- Get the previous rate for comparison
        SELECT final_rate INTO old_rate_record
        FROM rate_phases_v2
        WHERE loan_id = NEW.loan_id
        AND is_active = FALSE
        ORDER BY effective_date DESC
        LIMIT 1;
        
        -- Log rate change event
        INSERT INTO loan_event_history (loan_id, event_type, event_description, created_by, metadata)
        VALUES (
            NEW.loan_id,
            'RateChange',
            'Interest rate changed to ' || NEW.final_rate || '% effective from ' || NEW.effective_date,
            NEW.created_by,
            json_build_object(
                'old_rate', COALESCE(old_rate_record.final_rate, 0),
                'new_rate', NEW.final_rate,
                'effective_date', NEW.effective_date,
                'benchmark', NEW.benchmark,
                'benchmark_rate', NEW.benchmark_rate,
                'spread', NEW.spread
            )
        );
        
        RETURN NEW;
    END IF;
    
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- Create trigger for rate_phases_v2 table
DROP TRIGGER IF EXISTS rate_phase_insert_trigger ON rate_phases_v2;
CREATE TRIGGER rate_phase_insert_trigger
    AFTER INSERT ON rate_phases_v2
    FOR EACH ROW
    EXECUTE FUNCTION handle_rate_phase_events();

-- =====================================================
-- LOAN CHARGES TABLE TRIGGERS
-- =====================================================

-- Function to handle loan charge events
CREATE OR REPLACE FUNCTION handle_loan_charge_events()
RETURNS TRIGGER AS $$
DECLARE
    total_charges DECIMAL(15,2);
BEGIN
    IF TG_OP = 'INSERT' THEN
        -- Calculate total charges for the loan
        SELECT COALESCE(SUM(amount), 0) + NEW.amount
        INTO total_charges
        FROM loan_charges
        WHERE loan_id = NEW.loan_id;
        
        -- Update loan table with new total charges
        UPDATE loan
        SET total_charges = total_charges,
            updated_at = NOW()
        WHERE loan_id = NEW.loan_id;
        
        -- Log charge added event
        INSERT INTO loan_event_history (loan_id, event_type, event_description, created_by, metadata)
        VALUES (
            NEW.loan_id,
            'ChargeAdded',
            'Charge of ' || NEW.amount || ' (' || NEW.charge_type || ') added',
            NEW.created_by,
            json_build_object(
                'charge_type', NEW.charge_type,
                'amount', NEW.amount,
                'charge_date', NEW.charge_date,
                'due_date', NEW.due_date,
                'is_upfront', NEW.is_upfront,
                'tax_amount', NEW.tax_amount,
                'total_charges_after', total_charges
            )
        );
        
        RETURN NEW;
    END IF;
    
    -- Handle charge payment updates
    IF TG_OP = 'UPDATE' AND OLD.is_paid != NEW.is_paid THEN
        INSERT INTO loan_event_history (loan_id, event_type, event_description, created_by, metadata)
        VALUES (
            NEW.loan_id,
            'ChargePayment',
            CASE WHEN NEW.is_paid THEN 'Charge paid: ' ELSE 'Charge payment reversed: ' END || 
            NEW.charge_type || ' (' || NEW.amount || ')',
            NEW.created_by,
            json_build_object(
                'charge_id', NEW.charge_id,
                'charge_type', NEW.charge_type,
                'amount', NEW.amount,
                'is_paid', NEW.is_paid,
                'payment_date', NOW()
            )
        );
        
        RETURN NEW;
    END IF;
    
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- Create triggers for loan_charges table
DROP TRIGGER IF EXISTS loan_charge_insert_trigger ON loan_charges;
CREATE TRIGGER loan_charge_insert_trigger
    AFTER INSERT ON loan_charges
    FOR EACH ROW
    EXECUTE FUNCTION handle_loan_charge_events();

DROP TRIGGER IF EXISTS loan_charge_update_trigger ON loan_charges;
CREATE TRIGGER loan_charge_update_trigger
    AFTER UPDATE ON loan_charges
    FOR EACH ROW
    EXECUTE FUNCTION handle_loan_charge_events();

-- =====================================================
-- UTILITY FUNCTIONS
-- =====================================================

-- Function to get loan summary with all calculated fields
CREATE OR REPLACE FUNCTION get_loan_summary(p_loan_id VARCHAR(20))
RETURNS TABLE (
    loan_id VARCHAR(20),
    customer_id VARCHAR(20),
    customer_name VARCHAR(100),
    sanction_amount DECIMAL(15,2),
    total_disbursed DECIMAL(15,2),
    outstanding_principal DECIMAL(15,2),
    total_charges DECIMAL(15,2),
    current_rate DECIMAL(8,4),
    loan_status VARCHAR(20),
    sanctioned_date DATE,
    maturity_date DATE
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        l.loan_id,
        l.customer_id,
        c.name as customer_name,
        l.sanction_amount,
        l.total_disbursed,
        l.outstanding_principal,
        l.total_charges,
        COALESCE(rp.final_rate, 0) as current_rate,
        l.status as loan_status,
        l.sanctioned_date,
        l.maturity_date
    FROM loan l
    LEFT JOIN customers c ON l.customer_id = c.customer_id
    LEFT JOIN rate_phases_v2 rp ON l.loan_id = rp.loan_id AND rp.is_active = TRUE
    WHERE l.loan_id = p_loan_id;
END;
$$ LANGUAGE plpgsql;

-- Function to get active loans for a customer
CREATE OR REPLACE FUNCTION get_active_loans_for_customer(p_customer_id VARCHAR(20))
RETURNS TABLE (
    loan_id VARCHAR(20),
    sanction_amount DECIMAL(15,2),
    total_disbursed DECIMAL(15,2),
    outstanding_principal DECIMAL(15,2),
    current_rate DECIMAL(8,4),
    sanctioned_date DATE
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        l.loan_id,
        l.sanction_amount,
        l.total_disbursed,
        l.outstanding_principal,
        COALESCE(rp.final_rate, 0) as current_rate,
        l.sanctioned_date
    FROM loan l
    LEFT JOIN rate_phases_v2 rp ON l.loan_id = rp.loan_id AND rp.is_active = TRUE
    WHERE l.customer_id = p_customer_id 
    AND l.status = 'ACTIVE'
    ORDER BY l.sanctioned_date DESC;
END;
$$ LANGUAGE plpgsql;

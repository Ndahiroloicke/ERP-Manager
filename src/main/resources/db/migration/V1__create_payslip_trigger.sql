-- Function to generate message when payslip status is updated to PAID
CREATE OR REPLACE FUNCTION generate_payslip_message()
RETURNS TRIGGER AS $$
DECLARE
    emp_first_name VARCHAR;
    emp_employee_id VARCHAR;
    month_name VARCHAR;
    msg_text VARCHAR;
    month_year_text VARCHAR;
BEGIN
    -- Only trigger when status changes to PAID
    IF NEW.status = 'PAID' AND (OLD.status IS NULL OR OLD.status != 'PAID') THEN
        -- Get employee details
        SELECT first_name, employee_id INTO emp_first_name, emp_employee_id
        FROM employees WHERE id = NEW.employee_id;

        -- Build month name
        month_name := CASE NEW.month
            WHEN 1 THEN 'January'
            WHEN 2 THEN 'February'
            WHEN 3 THEN 'March'
            WHEN 4 THEN 'April'
            WHEN 5 THEN 'May'
            WHEN 6 THEN 'June'
            WHEN 7 THEN 'July'
            WHEN 8 THEN 'August'
            WHEN 9 THEN 'September'
            WHEN 10 THEN 'October'
            WHEN 11 THEN 'November'
            WHEN 12 THEN 'December'
        END;

        month_year_text := month_name || '/' || NEW.year;

        -- Build message
        msg_text := 'Dear ' || emp_first_name ||
                    ' Your salary of ' || month_year_text ||
                    ' from ' || COALESCE(NEW.institution, 'Government of Rwanda') ||
                    ' ' || NEW.net_salary ||
                    ' has been credited to your ' || emp_employee_id ||
                    ' account Successfully.';

        -- Insert message
        INSERT INTO messages (employee_id, message, month_year)
        VALUES (NEW.employee_id, msg_text, month_year_text);
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create trigger on payslips table
DROP TRIGGER IF EXISTS payslip_paid_trigger ON payslips;
CREATE TRIGGER payslip_paid_trigger
    AFTER UPDATE ON payslips
    FOR EACH ROW
    EXECUTE FUNCTION generate_payslip_message();

-- Also create a procedure that can be called to approve payroll and generate messages
CREATE OR REPLACE PROCEDURE approve_payroll_procedure(p_month INTEGER, p_year INTEGER)
LANGUAGE plpgsql
AS $$
DECLARE
    payslip_cursor CURSOR FOR
        SELECT id FROM payslips
        WHERE month = p_month AND year = p_year AND status = 'PENDING';
    payslip_record RECORD;
BEGIN
    OPEN payslip_cursor;
    LOOP
        FETCH payslip_cursor INTO payslip_record;
        EXIT WHEN NOT FOUND;

        -- Update status to PAID (this will trigger the message generation)
        UPDATE payslips SET status = 'PAID' WHERE id = payslip_record.id;
    END LOOP;
    CLOSE payslip_cursor;
END;
$$;

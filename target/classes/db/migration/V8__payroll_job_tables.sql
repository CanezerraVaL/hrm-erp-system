-- V8__payroll_job_tables.sql
-- Purpose: Payroll Job Tracking & Bank Export Logs

-- 1. Payroll Job Execution Log
CREATE TABLE IF NOT EXISTS payroll_job_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    job_name VARCHAR(100) NOT NULL,
    execution_date TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING', -- PENDING, SUCCESS, FAILED
    records_processed INTEGER DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Bank Export Log
CREATE TABLE IF NOT EXISTS bank_export_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    month INTEGER NOT NULL,
    year INTEGER NOT NULL,
    export_format VARCHAR(10) DEFAULT 'CSV', -- CSV, Excel
    file_path VARCHAR(255),
    exported_by UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_payroll_job_date ON payroll_job_logs(execution_date);
CREATE INDEX IF NOT EXISTS idx_bank_export_month ON bank_export_logs(month, year);
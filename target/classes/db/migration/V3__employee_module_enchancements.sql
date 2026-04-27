-- V3__employee_module_enhancements.sql
-- Add sequence table for auto employee ID generation

CREATE TABLE IF NOT EXISTS db_sequences (
    seq_name VARCHAR(50) PRIMARY KEY,
    current_value BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Initialize Employee Code Sequence
INSERT INTO db_sequences (seq_name, current_value, updated_at) 
VALUES ('employee_code_seq', 0, NOW())
ON CONFLICT (seq_name) DO NOTHING;

-- Add soft delete column if not exists (for future use)
ALTER TABLE employees ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP WITH TIME ZONE;
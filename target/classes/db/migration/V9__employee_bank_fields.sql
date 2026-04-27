-- V9__employee_bank_fields.sql
ALTER TABLE IF EXISTS employees 
ADD COLUMN IF NOT EXISTS bank_name VARCHAR(100),
ADD COLUMN IF NOT EXISTS bank_account_number VARCHAR(50),
ADD COLUMN IF NOT EXISTS bank_branch VARCHAR(100),
ADD COLUMN IF NOT EXISTS bank_ifsc_code VARCHAR(20),
ADD COLUMN IF NOT EXISTS bank_routing_number VARCHAR(20);

CREATE INDEX IF NOT EXISTS idx_employee_account ON employees(bank_account_number);
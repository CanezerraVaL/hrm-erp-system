-- V4__document_and_history_tables.sql
-- Purpose: Add support for Employee Documents and Employment History Tracking
-- Date: 2026-03-16
-- NOTE: Updated to use UUID to match V1-V3 Schema

-- 1. Employee Documents Table
CREATE TABLE IF NOT EXISTS employee_documents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL,
    file_name_original VARCHAR(255) NOT NULL,
    file_name_stored VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    uploaded_by UUID NOT NULL,
    uploaded_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_emp_doc_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_emp_doc_employee_id ON employee_documents(employee_id);

-- 2. Employment History Table
CREATE TABLE IF NOT EXISTS employment_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL,
    change_type VARCHAR(50) NOT NULL,
    old_value VARCHAR(255),
    new_value VARCHAR(255),
    field_changed VARCHAR(100) NOT NULL,
    changed_by UUID NOT NULL,
    changed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_emp_hist_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_emp_hist_employee_id ON employment_history(employee_id);
CREATE INDEX IF NOT EXISTS idx_emp_hist_changed_at ON employment_history(changed_at);

-- 3. Comments
COMMENT ON TABLE employee_documents IS 'Stores metadata for employee uploaded files';
COMMENT ON TABLE employment_history IS 'Audit log for employee job changes';
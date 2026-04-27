-- V5__shift_and_attendance_tables.sql
-- Purpose: Shift Management, Attendance Tracking & Audit Log Enhancement
-- Date: 2026-03-17
-- Dependencies: V1 (Employees), V4 (Documents/History)

-- 1. Ensure UUID Extension (Idempotent)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 2. Shifts Table
-- Defines standard working hours (e.g., Morning 9-6, Night 9-6)
CREATE TABLE IF NOT EXISTS shifts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(50) NOT NULL,             -- e.g., "General Shift", "Night Shift"
    code VARCHAR(50) UNIQUE NOT NULL,      -- e.g., "GEN", "NIGHT"
    start_time TIME NOT NULL,              -- e.g., 09:00:00
    end_time TIME NOT NULL,                -- e.g., 18:00:00
    grace_period_minutes INTEGER DEFAULT 0,-- Minutes allowed after start_time before 'Late'
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_shift_code ON shifts(code);

-- 3. Employee Shift Assignment
-- Links an employee to a specific shift for a given period
CREATE TABLE IF NOT EXISTS employee_shifts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL,
    shift_id UUID NOT NULL,
    effective_from DATE NOT NULL,
    effective_to DATE,                     -- NULL means indefinite/current
    assigned_by UUID NOT NULL,             -- HR/Admin who assigned
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_emp_shift_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT fk_emp_shift_shift FOREIGN KEY (shift_id) REFERENCES shifts(id) ON DELETE CASCADE,
    CONSTRAINT fk_emp_shift_assigned FOREIGN KEY (assigned_by) REFERENCES employees(id),
    
    -- Ensure only one active shift assignment starts on a specific date per employee
    UNIQUE(employee_id, effective_from)
);

CREATE INDEX IF NOT EXISTS idx_emp_shift_employee ON employee_shifts(employee_id);
CREATE INDEX IF NOT EXISTS idx_emp_shift_dates ON employee_shifts(effective_from, effective_to);

-- 4. Attendance Records
-- Daily log of punch-in/out
CREATE TABLE IF NOT EXISTS attendance_records (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL,
    attendance_date DATE NOT NULL,         -- The logical date (e.g., 2026-03-17)
    
    punch_in_time TIMESTAMP WITH TIME ZONE,
    punch_out_time TIMESTAMP WITH TIME ZONE,
    
    status VARCHAR(20) DEFAULT 'PENDING',  -- PENDING, PRESENT, LATE, ABSENT, HALF_DAY, LEAVE
    late_minutes INTEGER DEFAULT 0,
    work_duration_minutes INTEGER DEFAULT 0,
    
    punch_in_ip VARCHAR(45),               -- IPv4 or IPv6
    punch_out_ip VARCHAR(45),
    device_info VARCHAR(255),              -- User-Agent or Device ID
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_att_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    
    -- Critical: One record per employee per day
    UNIQUE(employee_id, attendance_date)
);

CREATE INDEX IF NOT EXISTS idx_att_employee_date ON attendance_records(employee_id, attendance_date);
CREATE INDEX IF NOT EXISTS idx_att_date ON attendance_records(attendance_date);
CREATE INDEX IF NOT EXISTS idx_att_status ON attendance_records(status);

-- 5. Merge: Audit Log Enhancement (From previous V5 plan)
-- Adding status column to audit_logs for better filtering
ALTER TABLE audit_logs
ADD COLUMN IF NOT EXISTS status VARCHAR(50) DEFAULT 'SUCCESS';

-- 6. Comments for Documentation
COMMENT ON TABLE shifts IS 'Master table for defining work shift timings';
COMMENT ON TABLE employee_shifts IS 'Mapping table assigning shifts to employees over time';
COMMENT ON TABLE attendance_records IS 'Daily attendance logs including punch times and status';
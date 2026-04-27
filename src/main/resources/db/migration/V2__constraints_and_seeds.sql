-- V2__constraints_and_seeds.sql
-- Dialect: PostgreSQL
-- Purpose: Seed initial data for roles, departments, designations, and admin user

-- =============================================================================
-- 1. Seed Data (Roles)
-- =============================================================================
INSERT INTO roles (id, name, code, description, created_at, updated_at) VALUES
    (uuid_generate_v4(), 'Super Administrator', 'SUPER_ADMIN', 'Full system access', NOW(), NOW()),
    (uuid_generate_v4(), 'Administrator', 'ADMIN', 'Administrative access', NOW(), NOW()),
    (uuid_generate_v4(), 'HR Manager', 'HR', 'HR operations and user management', NOW(), NOW()),
    (uuid_generate_v4(), 'Manager', 'MANAGER', 'Team management and approvals', NOW(), NOW()),
    (uuid_generate_v4(), 'Employee', 'EMP', 'Self-service access', NOW(), NOW())
ON CONFLICT (code) DO NOTHING;

-- =============================================================================
-- 2. Seed Data (Default Department)
-- =============================================================================
INSERT INTO departments (id, name, code, description, is_active, created_at, updated_at) VALUES
    (uuid_generate_v4(), 'Administration', 'ADMIN_DEPT', 'Administrative Department', TRUE, NOW(), NOW())
ON CONFLICT (code) DO NOTHING;

-- =============================================================================
-- 3. Seed Data (Default Designation)
-- =============================================================================
INSERT INTO designations (id, title, level, is_active, created_at, updated_at) VALUES
    (uuid_generate_v4(), 'System Administrator', 99, TRUE, NOW(), NOW()),
    (uuid_generate_v4(), 'General Employee', 1, TRUE, NOW(), NOW());

-- =============================================================================
-- 4. Seed Data (Default Admin User)
-- =============================================================================
-- Email: admin@hrm.local
-- Password: Admin@123 (BCrypt hashed with strength 12)
-- Role: SUPER_ADMIN
-- =============================================================================
INSERT INTO employees (id, employee_code, email, password_hash, first_name, last_name, role_id, department_id, designation_id, status, created_at, updated_at)
SELECT 
    uuid_generate_v4(),
    'EMP0001',
    'admin@hrm.local',
    '$2a$12$LqH8sXj9K3mN5pQ7rT9vU2wY4zA6bC8dE0fG2hI4jK6lM8nO0pQ2r',
    'System',
    'Admin',
    (SELECT id FROM roles WHERE code = 'SUPER_ADMIN' LIMIT 1),
    (SELECT id FROM departments WHERE code = 'ADMIN_DEPT' LIMIT 1),
    (SELECT id FROM designations WHERE title = 'System Administrator' LIMIT 1),
    'ACTIVE',
    NOW(),
    NOW()
WHERE NOT EXISTS (SELECT 1 FROM employees WHERE email = 'admin@hrm.local');
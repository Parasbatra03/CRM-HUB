-- Create Database
CREATE DATABASE IF NOT EXISTS crm_database;
USE crm_database;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    phone VARCHAR(20),
    department VARCHAR(100),
    role ENUM('ADMIN', 'MANAGER', 'SALES', 'VIEWER') NOT NULL DEFAULT 'SALES',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login DATETIME,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role),
    INDEX idx_active (active)
);

-- Leads Table
CREATE TABLE IF NOT EXISTS leads (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    company VARCHAR(150),
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20),
    status ENUM('NEW', 'CONTACTED', 'QUALIFIED', 'PROPOSAL', 'NEGOTIATION', 'CLOSED', 'LOST') NOT NULL DEFAULT 'NEW',
    deal_value DECIMAL(15, 2),
    notes LONGTEXT,
    source VARCHAR(100),
    assigned_to BIGINT,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_follow_up DATETIME,
    next_follow_up DATETIME,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (assigned_to) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_status (status),
    INDEX idx_assigned_to (assigned_to),
    INDEX idx_created_by (created_by),
    INDEX idx_email (email),
    INDEX idx_active (active)
);

-- Sales Reports Table
CREATE TABLE IF NOT EXISTS sales_reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sales_person_id BIGINT NOT NULL,
    report_date DATE NOT NULL,
    total_leads INT NOT NULL DEFAULT 0,
    new_leads INT NOT NULL DEFAULT 0,
    contacted_leads INT NOT NULL DEFAULT 0,
    qualified_leads INT NOT NULL DEFAULT 0,
    proposal_leads INT NOT NULL DEFAULT 0,
    closed_leads INT NOT NULL DEFAULT 0,
    lost_leads INT NOT NULL DEFAULT 0,
    total_deal_value DECIMAL(15, 2) DEFAULT 0.00,
    closed_deal_value DECIMAL(15, 2) DEFAULT 0.00,
    conversion_rate DECIMAL(5, 2) DEFAULT 0.00,
    remarks LONGTEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (sales_person_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_report (sales_person_id, report_date),
    INDEX idx_report_date (report_date),
    INDEX idx_sales_person (sales_person_id)
);

-- Insert Demo Admin User (password: admin123)
INSERT INTO users (username, email, password, first_name, last_name, role, active) VALUES
('admin', 'admin@crm.com', '$2a$10$9ej6LyIHnv6dNMkH4c5lJOBi9wvNGt0tVn4gN0tT5g9.B8klAp1Za', 'Admin', 'User', 'ADMIN', TRUE);

-- Insert Demo Sales Manager (password: manager123)
INSERT INTO users (username, email, password, first_name, last_name, role, active, department) VALUES
('manager', 'manager@crm.com', '$2a$10$9ej6LyIHnv6dNMkH4c5lJOBi9wvNGt0tVn4gN0tT5g9.B8klAp1Za', 'Sales', 'Manager', 'MANAGER', TRUE, 'Sales');

-- Insert Demo Sales Person (password: sales123)
INSERT INTO users (username, email, password, first_name, last_name, role, active, department) VALUES
('john', 'john@crm.com', '$2a$10$9ej6LyIHnv6dNMkH4c5lJOBi9wvNGt0tVn4gN0tT5g9.B8klAp1Za', 'John', 'Doe', 'SALES', TRUE, 'Sales'),
('sarah', 'sarah@crm.com', '$2a$10$9ej6LyIHnv6dNMkH4c5lJOBi9wvNGt0tVn4gN0tT5g9.B8klAp1Za', 'Sarah', 'Smith', 'SALES', TRUE, 'Sales'),
('mike', 'mike@crm.com', '$2a$10$9ej6LyIHnv6dNMkH4c5lJOBi9wvNGt0tVn4gN0tT5g9.B8klAp1Za', 'Michael', 'Johnson', 'SALES', TRUE, 'Sales');

-- Insert Sample Leads
INSERT INTO leads (first_name, last_name, company, email, phone, status, deal_value, source, assigned_to, created_by, notes) 
SELECT 'John', 'Anderson', 'Tech Solutions', 'john.anderson@tech.com', '555-0001', 'QUALIFIED', 50000, 'Website', 3, 1, 'Interested in enterprise plan'
UNION ALL
SELECT 'Sarah', 'Martinez', 'Digital Ventures', 'sarah@digital.com', '555-0002', 'PROPOSAL', 75000, 'Referral', 4, 1, 'Proposal sent'
UNION ALL
SELECT 'Mike', 'Brown', 'Cloud Systems', 'mike@cloud.com', '555-0003', 'NEW', 35000, 'LinkedIn', 5, 1, 'Initial contact'
UNION ALL
SELECT 'Emma', 'Wilson', 'Enterprise Tech', 'emma@enterprise.com', '555-0004', 'CLOSED', 120000, 'Event', 3, 1, 'Contract signed'
UNION ALL
SELECT 'David', 'Lee', 'Global Consulting', 'david@global.com', '555-0005', 'CONTACTED', 60000, 'Cold Call', 4, 1, 'Follow-up scheduled';

-- Display tables
SHOW TABLES;
SELECT * FROM users;
SELECT * FROM leads;
SELECT * FROM sales_reports;

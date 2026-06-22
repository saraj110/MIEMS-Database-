USE MIEMS;
GO

-- Run this once in SSMS after your main table creation + insertion scripts.
-- It adds one extra cashier for each branch and keeps the existing branch login accounts.

IF COL_LENGTH('Employee', 'username') IS NULL
BEGIN
    ALTER TABLE Employee ADD username VARCHAR(50) NULL;
END;
GO

IF COL_LENGTH('Employee', 'password') IS NULL
BEGIN
    ALTER TABLE Employee ADD password VARCHAR(50) NULL;
END;
GO

IF NOT EXISTS (SELECT 1 FROM Employee WHERE name = 'Johar Second Cashier' AND branch_id = 1 AND role_id = 3)
BEGIN
    INSERT INTO Employee (branch_id, role_id, name, salary, hire_date, username, password)
    VALUES (1, 3, 'Johar Second Cashier', 42000, GETDATE(), 'johar_cashier_2', NULL);
END;

IF NOT EXISTS (SELECT 1 FROM Employee WHERE name = 'DHA Second Cashier' AND branch_id = 2 AND role_id = 3)
BEGIN
    INSERT INTO Employee (branch_id, role_id, name, salary, hire_date, username, password)
    VALUES (2, 3, 'DHA Second Cashier', 42000, GETDATE(), 'dha_cashier_2', NULL);
END;

IF NOT EXISTS (SELECT 1 FROM Employee WHERE name = 'Gulberg Second Cashier' AND branch_id = 3 AND role_id = 3)
BEGIN
    INSERT INTO Employee (branch_id, role_id, name, salary, hire_date, username, password)
    VALUES (3, 3, 'Gulberg Second Cashier', 42000, GETDATE(), 'gulberg_cashier_2', NULL);
END;

-- These are the branch login accounts. They open the cashier-selection screen.
UPDATE Employee
SET username = 'johar_cashier', password = '1234'
WHERE employee_id = 3;

UPDATE Employee
SET username = 'dha_cashier', password = '1234'
WHERE employee_id = 6;

UPDATE Employee
SET username = 'gulberg_cashier', password = '1234'
WHERE employee_id = 9;

-- Owner logs in directly to dashboard and does not see cashier selection.
UPDATE Employee
SET username = 'owner', password = '1234'
WHERE employee_id = 1;

SELECT employee_id, name, branch_id, role_id, username, password
FROM Employee
ORDER BY branch_id, role_id, employee_id;

-- =====================================================
--   Simple Banking System - MySQL Database Setup
--   Run this script ONCE before starting the app
-- =====================================================

-- Step 1: Create the database (if it doesn't exist)
CREATE DATABASE IF NOT EXISTS banking_db;

-- Step 2: Use this database for all following commands
USE banking_db;

-- -------------------------------------------------------
-- NOTE: The tables below are created automatically by
-- Spring Boot/Hibernate when you run the application
-- (spring.jpa.hibernate.ddl-auto=update in application.properties)
--
-- You can also create them manually here if preferred:
-- -------------------------------------------------------

-- Accounts table
CREATE TABLE IF NOT EXISTS accounts (
    account_number  BIGINT AUTO_INCREMENT PRIMARY KEY,
    holder_name     VARCHAR(100) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,          -- BCrypt hashed password
    balance         DOUBLE NOT NULL DEFAULT 0.0,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Transactions table
CREATE TABLE IF NOT EXISTS transactions (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number    BIGINT NOT NULL,
    type              VARCHAR(20) NOT NULL,          -- DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT
    amount            DOUBLE NOT NULL,
    description       VARCHAR(255),
    transaction_date  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    balance_after     DOUBLE,

    -- Foreign key: transactions.account_number references accounts.account_number
    -- ON DELETE CASCADE means if an account is deleted, all its transactions are too
    CONSTRAINT fk_account FOREIGN KEY (account_number) REFERENCES accounts(account_number)
        ON DELETE CASCADE
);

-- Index on account_number in transactions for faster lookups
CREATE INDEX idx_transactions_account ON transactions(account_number);

-- -------------------------------------------------------
-- Verify the setup
-- -------------------------------------------------------
SHOW TABLES;
DESCRIBE accounts;
DESCRIBE transactions;

-- -------------------------------------------------------
-- Sample query to verify after running the app:
-- -------------------------------------------------------
-- SELECT * FROM accounts;
-- SELECT * FROM transactions ORDER BY transaction_date DESC;

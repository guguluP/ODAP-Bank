-- V1__rename_transactions_timestamp.sql
-- Rename 'timestamp' column to 'created_at' and update indexes
ALTER TABLE transactions CHANGE `timestamp` `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;
DROP INDEX IF EXISTS idx_transactions_timestamp;
CREATE INDEX IF NOT EXISTS idx_transactions_created_at ON transactions(created_at);

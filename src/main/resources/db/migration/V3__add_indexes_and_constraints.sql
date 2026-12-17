-- Índice para ordenação do extrato (created_at)
CREATE INDEX idx_transactions_created_at ON transactions(created_at DESC);

-- Constraint de saldo não negativo
ALTER TABLE accounts ADD CONSTRAINT chk_accounts_balance_non_negative CHECK (balance >= 0);
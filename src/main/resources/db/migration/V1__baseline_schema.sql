-- V1: schema completo do banco
-- Baseado no dump de 2026-12-20, com ajustes:
-- - removida coluna deleted de accounts (substituída por status)
-- - status em accounts como NOT NULL DEFAULT 'ACTIVE'
-- - removido índice idx_transactions_created_at (criado no V3)
-- - removida constraint chk_accounts_balance_non_negative (criada no V3)

CREATE TABLE `customers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cpf` varchar(11) NOT NULL,
  `data_creation` datetime(6) NOT NULL,
  `email` varchar(255) NOT NULL,
  `name` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `status` enum('ACTIVE','BLOCKED','CLOSED') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKbuwn90gk0t1t27rrypqmjag9o` (`cpf`),
  UNIQUE KEY `UKrfbvkrffamfql7cjmen8v976v` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `accounts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `account_number` varchar(10) NOT NULL,
  `agency` varchar(4) NOT NULL,
  `balance` decimal(15,2) NOT NULL,
  `type` varchar(255) NOT NULL,
  `version` bigint NOT NULL,
  `status` enum('ACTIVE','BLOCKED','CLOSED') NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6kplolsdtr3slnvx97xsy2kc8` (`account_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `account_holders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `holder_type` enum('JOINT','PRIMARY') NOT NULL,
  `mandate_type` enum('AND','OR') NOT NULL,
  `account_id` bigint NOT NULL,
  `customer_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKcvr366fdflsfmgurxy7n6c8yg` (`account_id`),
  KEY `FK4yge9f0c17hq0huu99u9v781h` (`customer_id`),
  CONSTRAINT `FK4yge9f0c17hq0huu99u9v781h` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
  CONSTRAINT `FKcvr366fdflsfmgurxy7n6c8yg` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `transactions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `amount` decimal(15,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `type` enum('DEPOSIT','TRANSFER','WITHDRAWAL') NOT NULL,
  `reverses_transaction_id` bigint DEFAULT NULL,
  `status` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `ledger_entries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `amount` decimal(15,2) NOT NULL,
  `entry_type` enum('CREDIT','DEBIT') NOT NULL,
  `account_id` bigint NOT NULL,
  `transaction_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKccr7q587j5bf49xqb0fqieefp` (`account_id`),
  KEY `FKgwcsld4m3g325l66qro45i14x` (`transaction_id`),
  CONSTRAINT `FKccr7q587j5bf49xqb0fqieefp` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`),
  CONSTRAINT `FKgwcsld4m3g325l66qro45i14x` FOREIGN KEY (`transaction_id`) REFERENCES `transactions` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `idempotency_records` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `idempotency_key` varchar(255) NOT NULL,
  `request_hash` varchar(255) NOT NULL,
  `response_body` text,
  `status_code` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKol0gjg0uap11mq1y9ug506f1i` (`idempotency_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
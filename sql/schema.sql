CREATE DATABASE IF NOT EXISTS estoque CHARACTER SET utf8mb4;

USE estoque;

CREATE TABLE IF NOT EXISTS produto (
    codigo     INT AUTO_INCREMENT PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,
    quantidade INT NOT NULL,
    CONSTRAINT chk_quantidade CHECK (quantidade >= 0)
);

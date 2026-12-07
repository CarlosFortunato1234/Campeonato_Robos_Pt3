--Criação do banco de dados
CREATE DATABASE IF NOT EXISTS campeonato_robos
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campeonato_robos;
-- criacao da tabeal robo
CREATE TABLE IF NOT EXISTS robo (
    codigo INT NOT NULL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    ataque INT NOT NULL,
    defesa INT NOT NULL,
    energia INT NOT NULL DEFAULT 100,
    vitorias INT NOT NULL DEFAULT 0,
    derrotas INT NOT NULL DEFAULT 0,
    empates INT NOT NULL DEFAULT 0,
    pontos INT NOT NULL DEFAULT 0,
    tipo VARCHAR(12) COLLATE utf8mb4_bin NOT NULL,
    --  algumas restrições pra reforçar as validações do Java.
    CHECK (codigo > 0),
    CHECK (CHAR_LENGTH(TRIM(nome)) > 0),
    CHECK (ataque BETWEEN 10 AND 30),
    CHECK (defesa BETWEEN 0 AND 20),
    CHECK (energia BETWEEN 0 AND 100),
    CHECK (vitorias >= 0 AND derrotas >= 0 AND empates >= 0 AND pontos >= 0),
    CHECK (tipo IN ('ofensivo', 'defensivo', 'equilibrado'))
  
) ENGINE=InnoDB;

CREATE TABLE usuarios (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    email       VARCHAR(254) NOT NULL UNIQUE,
    senha_hash  VARCHAR(100) NOT NULL,
    role        VARCHAR(20)  NOT NULL,
    ativo       BIT(1)       NOT NULL DEFAULT b'1'
);

CREATE TABLE refresh_tokens (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    token_hash  VARCHAR(64)  NOT NULL UNIQUE,
    usuario_id  BIGINT       NOT NULL,
    expira_em   TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_refresh_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

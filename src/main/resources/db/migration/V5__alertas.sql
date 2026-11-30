CREATE TABLE regras_alerta (
    id              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    dispositivo_id  BIGINT       NOT NULL,
    metrica         VARCHAR(50)  NOT NULL,
    operador        VARCHAR(20)  NOT NULL,
    limite          DOUBLE       NOT NULL,
    nivel           VARCHAR(20)  NOT NULL,
    ativa           BIT(1)       NOT NULL DEFAULT b'1',
    criada_em       TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_regra_dispositivo FOREIGN KEY (dispositivo_id) REFERENCES dispositivos (id)
);

CREATE INDEX idx_regras_dispositivo ON regras_alerta (dispositivo_id, ativa);

-- O alerta guarda o texto e o dispositivo: continua no histórico se a regra for excluída.
CREATE TABLE alertas (
    id              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    regra_id        BIGINT       NULL,
    dispositivo_id  BIGINT       NOT NULL,
    metrica         VARCHAR(50)  NOT NULL,
    nivel           VARCHAR(20)  NOT NULL,
    mensagem        VARCHAR(255) NOT NULL,
    inicio          TIMESTAMP(6) NOT NULL,
    fim             TIMESTAMP(6) NULL,
    ativo           BIT(1)       NOT NULL DEFAULT b'1',
    CONSTRAINT fk_alerta_regra FOREIGN KEY (regra_id) REFERENCES regras_alerta (id) ON DELETE SET NULL,
    CONSTRAINT fk_alerta_dispositivo FOREIGN KEY (dispositivo_id) REFERENCES dispositivos (id)
);

CREATE INDEX idx_alertas_regra_ativo ON alertas (regra_id, ativo);
CREATE INDEX idx_alertas_inicio ON alertas (inicio, id);

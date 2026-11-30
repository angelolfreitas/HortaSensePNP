CREATE TABLE tipos_dispositivo (
    id    BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome  VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE metricas (
    id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tipo_id    BIGINT       NOT NULL,
    chave      VARCHAR(50)  NOT NULL,
    rotulo     VARCHAR(100) NOT NULL,
    unidade    VARCHAR(20),
    tipo_dado  VARCHAR(20)  NOT NULL,
    exibicao   VARCHAR(20)  NOT NULL,
    minimo     DOUBLE,
    maximo     DOUBLE,
    CONSTRAINT uk_metrica_tipo_chave UNIQUE (tipo_id, chave),
    CONSTRAINT fk_metrica_tipo FOREIGN KEY (tipo_id) REFERENCES tipos_dispositivo (id)
);

CREATE TABLE dispositivos (
    id       BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    codigo   VARCHAR(100) NOT NULL UNIQUE,
    nome     VARCHAR(100) NOT NULL,
    tipo_id  BIGINT       NOT NULL,
    CONSTRAINT fk_dispositivo_tipo FOREIGN KEY (tipo_id) REFERENCES tipos_dispositivo (id)
);

-- O que hoje é fixo no código vira o primeiro tipo cadastrado.
INSERT INTO tipos_dispositivo (nome) VALUES ('Estacao de horta');

INSERT INTO metricas (tipo_id, chave, rotulo, unidade, tipo_dado, exibicao, minimo, maximo)
SELECT id, 'air_temperature_c', 'Temperatura do ar', '°C', 'NUMERO', 'LINHA', -55, 125 FROM tipos_dispositivo WHERE nome = 'Estacao de horta';
INSERT INTO metricas (tipo_id, chave, rotulo, unidade, tipo_dado, exibicao, minimo, maximo)
SELECT id, 'air_humidity_pct', 'Umidade do ar', '%', 'NUMERO', 'LINHA', 0, 100 FROM tipos_dispositivo WHERE nome = 'Estacao de horta';
INSERT INTO metricas (tipo_id, chave, rotulo, unidade, tipo_dado, exibicao, minimo, maximo)
SELECT id, 'soil_temperature_c', 'Temperatura do solo', '°C', 'NUMERO', 'LINHA', -55, 125 FROM tipos_dispositivo WHERE nome = 'Estacao de horta';
INSERT INTO metricas (tipo_id, chave, rotulo, unidade, tipo_dado, exibicao, minimo, maximo)
SELECT id, 'soil_moisture_pct', 'Umidade do solo', '%', 'NUMERO', 'LINHA', 0, 100 FROM tipos_dispositivo WHERE nome = 'Estacao de horta';
INSERT INTO metricas (tipo_id, chave, rotulo, unidade, tipo_dado, exibicao, minimo, maximo)
SELECT id, 'soil_adc', 'Leitura ADC do solo', NULL, 'NUMERO', 'NUMERO', 0, 4095 FROM tipos_dispositivo WHERE nome = 'Estacao de horta';
INSERT INTO metricas (tipo_id, chave, rotulo, unidade, tipo_dado, exibicao, minimo, maximo)
SELECT id, 'irrigation_status', 'Condição hídrica', NULL, 'TEXTO', 'TEXTO', NULL, NULL FROM tipos_dispositivo WHERE nome = 'Estacao de horta';
INSERT INTO metricas (tipo_id, chave, rotulo, unidade, tipo_dado, exibicao, minimo, maximo)
SELECT id, 'uptime_ms', 'Tempo de operação', 'ms', 'NUMERO', 'NUMERO', 0, NULL FROM tipos_dispositivo WHERE nome = 'Estacao de horta';

INSERT INTO dispositivos (codigo, nome, tipo_id)
SELECT 'hortasense_01', 'Horta 01', id FROM tipos_dispositivo WHERE nome = 'Estacao de horta';

-- Outros códigos que já existam nas leituras.
INSERT INTO dispositivos (codigo, nome, tipo_id)
SELECT d.codigo, d.codigo, t.id
FROM (SELECT DISTINCT CAST(device AS CHAR(100)) AS codigo FROM medicoes) d
JOIN tipos_dispositivo t ON t.nome = 'Estacao de horta'
WHERE d.codigo <> 'hortasense_01';

-- Colunas novas aceitam nulo nesta fase de transição.
ALTER TABLE medicoes
    ADD COLUMN dispositivo_id BIGINT,
    ADD COLUMN valores JSON,
    ADD CONSTRAINT fk_medicao_dispositivo FOREIGN KEY (dispositivo_id) REFERENCES dispositivos (id);

UPDATE medicoes m
JOIN dispositivos d ON d.codigo = m.device
SET m.dispositivo_id = d.id,
    m.valores = JSON_OBJECT(
    'air_temperature_c', m.air_temperature_c,
    'air_humidity_pct', m.air_humidity_pct,
    'soil_temperature_c', m.soil_temperature_c,
    'soil_moisture_pct', m.soil_moisture_pct,
    'soil_adc', m.soil_adc,
    'irrigation_status', m.irrigation_status,
    'uptime_ms', m.uptime_ms);

-- Esquema PROVISÓRIO, deduzido do código Python e do JSON de exemplo do README.
CREATE TABLE medicoes (
    id                  BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    received_at         TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    device              TEXT         NOT NULL,
    air_temperature_c   DOUBLE,
    air_humidity_pct    DOUBLE,
    soil_temperature_c  DOUBLE,
    soil_moisture_pct   DOUBLE,
    soil_adc            INT,
    irrigation_status   TEXT,
    uptime_ms           BIGINT
);

CREATE INDEX idx_medicoes_received_at ON medicoes (received_at, id);

-- Converte leituras inseridas sem o formato genérico depois da V3.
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
    'uptime_ms', m.uptime_ms)
WHERE m.dispositivo_id IS NULL;

CREATE INDEX idx_medicoes_dispositivo ON medicoes (dispositivo_id, received_at, id);

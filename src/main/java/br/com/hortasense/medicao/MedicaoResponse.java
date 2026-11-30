package br.com.hortasense.medicao;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;

public record MedicaoResponse(
        Long id,
        @JsonProperty("received_at") OffsetDateTime receivedAt,
        String device,
        @JsonProperty("air_temperature_c") Double airTemperatureC,
        @JsonProperty("air_humidity_pct") Double airHumidityPct,
        @JsonProperty("soil_temperature_c") Double soilTemperatureC,
        @JsonProperty("soil_moisture_pct") Double soilMoisturePct,
        @JsonProperty("soil_adc") Integer soilAdc,
        @JsonProperty("irrigation_status") String irrigationStatus,
        @JsonProperty("uptime_ms") Long uptimeMs) {

    static MedicaoResponse de(Medicao m) {
        return new MedicaoResponse(m.getId(), m.getReceivedAt(), m.getDevice(),
                m.getAirTemperatureC(), m.getAirHumidityPct(), m.getSoilTemperatureC(),
                m.getSoilMoisturePct(), m.getSoilAdc(), m.getIrrigationStatus(), m.getUptimeMs());
    }
}

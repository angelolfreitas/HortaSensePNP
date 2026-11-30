package br.com.hortasense.mqtt;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record Telemetria(
        @NotBlank String device,
        @NotNull @DecimalMin("-55") @DecimalMax("125") @JsonProperty("air_temperature_c") Double airTemperatureC,
        @NotNull @DecimalMin("0") @DecimalMax("100") @JsonProperty("air_humidity_pct") Double airHumidityPct,
        @NotNull @DecimalMin("-55") @DecimalMax("125") @JsonProperty("soil_temperature_c") Double soilTemperatureC,
        @NotNull @DecimalMin("0") @DecimalMax("100") @JsonProperty("soil_moisture_pct") Double soilMoisturePct,
        @NotNull @Min(0) @Max(4095) @JsonProperty("soil_adc") Integer soilAdc,
        @NotNull @Pattern(regexp = "UMIDADE_ADEQUADA|ATENCAO_HIDRICA|NECESSIDADE_IRRIGACAO")
        @JsonProperty("irrigation_status") String irrigationStatus,
        @NotNull @Min(0) @JsonProperty("uptime_ms") Long uptimeMs) {
}

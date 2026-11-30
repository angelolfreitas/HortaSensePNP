package br.com.hortasense.medicao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

@Entity
@Table(name = "medicoes")
public class Medicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "received_at", nullable = false)
    private OffsetDateTime receivedAt;

    @Column(nullable = false, columnDefinition = "text")
    private String device;

    @Column(name = "air_temperature_c")
    private Double airTemperatureC;

    @Column(name = "air_humidity_pct")
    private Double airHumidityPct;

    @Column(name = "soil_temperature_c")
    private Double soilTemperatureC;

    @Column(name = "soil_moisture_pct")
    private Double soilMoisturePct;

    @Column(name = "soil_adc")
    private Integer soilAdc;

    @Column(name = "irrigation_status", columnDefinition = "text")
    private String irrigationStatus;

    @Column(name = "uptime_ms")
    private Long uptimeMs;

    protected Medicao() {
    }

    // Formato genérico: é o que vale para qualquer dispositivo.
    @Column(name = "dispositivo_id")
    private Long dispositivoId;

    @Column(columnDefinition = "json")
    private String valores;

    public static Medicao criar(String device, Long dispositivoId, String valores) {
        Medicao m = new Medicao();
        m.receivedAt = OffsetDateTime.now(ZoneOffset.UTC);
        m.device = device;
        m.dispositivoId = dispositivoId;
        m.valores = valores;
        return m;
    }

    /** Colunas antigas, usadas pelo painel atual da horta até a etapa 4. */
    public void preencherColunasDaHorta(Map<String, Object> v) {
        airTemperatureC = decimal(v, "air_temperature_c");
        airHumidityPct = decimal(v, "air_humidity_pct");
        soilTemperatureC = decimal(v, "soil_temperature_c");
        soilMoisturePct = decimal(v, "soil_moisture_pct");
        soilAdc = v.get("soil_adc") instanceof Number n ? n.intValue() : null;
        irrigationStatus = v.get("irrigation_status") instanceof String t ? t : null;
        uptimeMs = v.get("uptime_ms") instanceof Number n ? n.longValue() : null;
    }

    private static Double decimal(Map<String, Object> v, String chave) {
        return v.get(chave) instanceof Number n ? n.doubleValue() : null;
    }

    public String getValores() { return valores; }
    public Long getId() { return id; }
    public OffsetDateTime getReceivedAt() { return receivedAt; }
    public String getDevice() { return device; }
    public Double getAirTemperatureC() { return airTemperatureC; }
    public Double getAirHumidityPct() { return airHumidityPct; }
    public Double getSoilTemperatureC() { return soilTemperatureC; }
    public Double getSoilMoisturePct() { return soilMoisturePct; }
    public Integer getSoilAdc() { return soilAdc; }
    public String getIrrigationStatus() { return irrigationStatus; }
    public Long getUptimeMs() { return uptimeMs; }
}

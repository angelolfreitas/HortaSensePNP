package br.com.hortasense.mqtt;

import jakarta.validation.Validator;
import br.com.hortasense.leitura.LeituraService;
import java.util.Map;
import java.util.LinkedHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
public class TelemetriaService {

    private static final Logger log = LoggerFactory.getLogger(TelemetriaService.class);

    private final JsonMapper jsonMapper;
    private final Validator validator;
    private final LeituraService leituras;
    private final String device;

    public TelemetriaService(JsonMapper jsonMapper, Validator validator, LeituraService leituras,
                             @Value("${app.mqtt.device}") String device) {
        this.jsonMapper = jsonMapper;
        this.validator = validator;
        this.leituras = leituras;
        this.device = device;
    }

    /** Formato fixo do firmware atual da horta. */
    public void processar(String json) {
        Telemetria t = jsonMapper.readValue(json, Telemetria.class);
        if (t == null || !validator.validate(t).isEmpty()) {
            log.warn("Telemetria com campos ausentes ou inválidos; ignorada.");
            return;
        }
        if (!device.equals(t.device())) {
            log.warn("Mensagem de outro dispositivo ignorada.");
            return;
        }
        var valores = new LinkedHashMap<String, Object>();
        valores.put("air_temperature_c", t.airTemperatureC());
        valores.put("air_humidity_pct", t.airHumidityPct());
        valores.put("soil_temperature_c", t.soilTemperatureC());
        valores.put("soil_moisture_pct", t.soilMoisturePct());
        valores.put("soil_adc", t.soilAdc());
        valores.put("irrigation_status", t.irrigationStatus());
        valores.put("uptime_ms", t.uptimeMs());
        salvar(t.device(), valores);
    }

    /** Formato genérico; o código no tópico precisa ser o mesmo da mensagem. */
    public void processarGenerico(String codigoDoTopico, String json) {
        Generica g = jsonMapper.readValue(json, Generica.class);
        if (g == null || g.device() == null || !g.device().equals(codigoDoTopico)) {
            log.warn("O campo device não corresponde ao tópico; mensagem ignorada.");
            return;
        }
        salvar(g.device(), g.values());
    }

    private void salvar(String codigo, Map<String, Object> valores) {
        var salva = leituras.registrar(codigo, valores);
        log.info("Medição salva: id={}, dispositivo={}", salva.id(), salva.device());
    }

    record Generica(String device, Map<String, Object> values) {
    }
}

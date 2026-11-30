package br.com.hortasense.leitura;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;
import java.util.Map;

public record LeituraResposta(Long id,
                              @JsonProperty("received_at") OffsetDateTime receivedAt,
                              String device,
                              Map<String, Object> values) {
}

package br.com.hortasense.alerta;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

/** Formatos de entrada e saída da API de regras e alertas. */
public final class AlertaDtos {

    private AlertaDtos() {
    }

    public record NovaRegra(
            @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,100}") String dispositivo,
            @NotBlank @Size(max = 50) String metrica,
            @NotNull Operador operador,
            @NotNull Double limite,
            @NotNull NivelAlerta nivel,
            Boolean ativa) {
    }

    public record AlteracaoRegra(@NotNull Boolean ativa) {
    }

    public record RegraResposta(Long id, String dispositivo, String metrica, Operador operador,
                                double limite, NivelAlerta nivel, boolean ativa) {
        static RegraResposta de(RegraAlerta r) {
            return new RegraResposta(r.getId(), r.getDispositivo().getCodigo(), r.getMetrica(),
                    r.getOperador(), r.getLimite(), r.getNivel(), r.isAtiva());
        }
    }

    public record AlertaResposta(Long id,
                                 @JsonProperty("regra_id") Long regraId,
                                 String dispositivo,
                                 String metrica,
                                 NivelAlerta nivel,
                                 String mensagem,
                                 OffsetDateTime inicio,
                                 OffsetDateTime fim,
                                 boolean ativo) {
        static AlertaResposta de(Alerta a) {
            return new AlertaResposta(a.getId(), a.getRegraId(), a.getDispositivo().getCodigo(),
                    a.getMetrica(), a.getNivel(), a.getMensagem(), a.getInicio(), a.getFim(), a.isAtivo());
        }
    }
}

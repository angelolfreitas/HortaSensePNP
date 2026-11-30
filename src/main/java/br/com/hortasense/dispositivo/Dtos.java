package br.com.hortasense.dispositivo;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Formatos de entrada e saída da API de tipos e dispositivos. */
public final class Dtos {

    private Dtos() {
    }

    public record MetricaDto(
            @NotNull @Pattern(regexp = "[a-z][a-z0-9_]{0,49}") String chave,
            @NotBlank @Size(max = 100) String rotulo,
            @Size(max = 20) String unidade,
            @NotNull @JsonProperty("tipo_dado") TipoDado tipoDado,
            @NotNull Exibicao exibicao,
            Double minimo,
            Double maximo) {

        static MetricaDto de(Metrica m) {
            return new MetricaDto(m.getChave(), m.getRotulo(), m.getUnidade(), m.getTipoDado(),
                    m.getExibicao(), m.getMinimo(), m.getMaximo());
        }
    }

    public record NovoTipo(@NotBlank @Size(max = 100) String nome,
                           @NotEmpty @Size(max = 30) List<@NotNull @Valid MetricaDto> metricas) {
    }

    public record TipoResposta(Long id, String nome, List<MetricaDto> metricas) {
        static TipoResposta de(TipoDispositivo t) {
            return new TipoResposta(t.getId(), t.getNome(),
                    t.getMetricas().stream().map(MetricaDto::de).toList());
        }
    }

    public record NovoDispositivo(
            @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,100}") String codigo,
            @NotBlank @Size(max = 100) String nome,
            @NotNull @JsonProperty("tipo_id") Long tipoId) {
    }

    public record DispositivoResposta(Long id, String codigo, String nome, TipoResposta tipo) {
        static DispositivoResposta de(Dispositivo d) {
            return new DispositivoResposta(d.getId(), d.getCodigo(), d.getNome(), TipoResposta.de(d.getTipo()));
        }
    }
}

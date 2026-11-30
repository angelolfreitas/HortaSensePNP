package br.com.hortasense.leitura;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record PaginaLeituras(List<LeituraResposta> itens, int pagina, int tamanho,
                             @JsonProperty("tem_proxima") boolean temProxima) {
}

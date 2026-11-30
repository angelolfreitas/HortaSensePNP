package br.com.hortasense.medicao;

import java.util.List;

public record PaginaMedicoes(List<MedicaoResponse> itens, int pagina, int tamanho, boolean temProxima) {
}

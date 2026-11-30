package br.com.hortasense.leitura;

import br.com.hortasense.alerta.AlertaService;
import br.com.hortasense.dispositivo.Dispositivo;
import br.com.hortasense.dispositivo.DispositivoRepository;
import br.com.hortasense.dispositivo.Metrica;
import br.com.hortasense.medicao.Medicao;
import br.com.hortasense.medicao.MedicaoRepository;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** Grava e consulta leituras de qualquer dispositivo cadastrado. */
@Service
@Transactional(readOnly = true)
public class LeituraService {

    private static final int TAMANHO_MAXIMO = 1000;
    private static final int TEXTO_MAXIMO = 500;

    private final DispositivoRepository dispositivos;
    private final MedicaoRepository medicoes;
    private final JsonMapper jsonMapper;
    private final AlertaService alertas;
    private final String deviceDaHorta;

    public LeituraService(DispositivoRepository dispositivos, MedicaoRepository medicoes, JsonMapper jsonMapper,
                          AlertaService alertas, @Value("${app.mqtt.device}") String deviceDaHorta) {
        this.dispositivos = dispositivos;
        this.medicoes = medicoes;
        this.jsonMapper = jsonMapper;
        this.alertas = alertas;
        this.deviceDaHorta = deviceDaHorta;
    }

    /** Aceita leitura parcial, mas recusa a mensagem inteira se algum valor for inválido. */
    @Transactional
    public LeituraResposta registrar(String codigo, Map<String, Object> valores) {
        Dispositivo dispositivo = buscar(codigo);
        if (valores == null || valores.isEmpty()) {
            throw invalida("Envie ao menos um valor.");
        }
        Map<String, Metrica> metricas = dispositivo.getTipo().getMetricas().stream()
                .collect(Collectors.toMap(Metrica::getChave, Function.identity()));
        valores.forEach((chave, valor) -> validar(chave, valor, metricas.get(chave)));

        Medicao medicao = Medicao.criar(dispositivo.getCodigo(), dispositivo.getId(),
                jsonMapper.writeValueAsString(valores));
        if (dispositivo.getCodigo().equals(deviceDaHorta)) {
            medicao.preencherColunasDaHorta(valores);
        }
        Medicao salva = medicoes.save(medicao);
        alertas.avaliar(dispositivo, valores, salva.getReceivedAt());
        return resposta(salva);
    }

    public List<LeituraResposta> ultimas(String codigo, int limite) {
        validarTamanho(limite);
        return medicoes.buscarUltimasDoDispositivo(buscar(codigo).getId(), PageRequest.of(0, limite))
                .getContent().stream().map(this::resposta).toList();
    }

    public PaginaLeituras porPeriodo(String codigo, OffsetDateTime inicio, OffsetDateTime fim,
                                     int pagina, int tamanho) {
        if (!inicio.isBefore(fim)) {
            throw invalida("O horário final deve ser posterior ao inicial.");
        }
        if (pagina < 0) {
            throw invalida("A página não pode ser negativa.");
        }
        validarTamanho(tamanho);
        Slice<Medicao> resultado = medicoes.buscarPeriodoDoDispositivo(
                buscar(codigo).getId(), inicio, fim, PageRequest.of(pagina, tamanho));
        return new PaginaLeituras(resultado.getContent().stream().map(this::resposta).toList(),
                pagina, tamanho, resultado.hasNext());
    }

    private Dispositivo buscar(String codigo) {
        // A comparação do MySQL ignora maiúsculas; o código do aparelho precisa ser exato.
        return dispositivos.findByCodigo(codigo)
                .filter(d -> d.getCodigo().equals(codigo))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dispositivo não cadastrado."));
    }

    private static void validar(String chave, Object valor, Metrica metrica) {
        if (metrica == null) {
            throw invalida("Métrica não cadastrada para este tipo: " + chave);
        }
        boolean tipoCerto = switch (metrica.getTipoDado()) {
            case NUMERO -> valor instanceof Number n && Double.isFinite(n.doubleValue());
            case BOOLEANO -> valor instanceof Boolean;
            case TEXTO -> valor instanceof String t && t.length() <= TEXTO_MAXIMO;
        };
        if (!tipoCerto) {
            throw invalida("Valor com tipo inválido: " + chave);
        }
        if (valor instanceof Number n) {
            boolean abaixo = metrica.getMinimo() != null && n.doubleValue() < metrica.getMinimo();
            boolean acima = metrica.getMaximo() != null && n.doubleValue() > metrica.getMaximo();
            if (abaixo || acima) {
                throw invalida("Valor fora dos limites: " + chave);
            }
        }
    }

    private LeituraResposta resposta(Medicao m) {
        Map<String, Object> valores = new LinkedHashMap<>();
        if (m.getValores() != null) {
            valores = jsonMapper.readValue(m.getValores(), new TypeReference<LinkedHashMap<String, Object>>() {
            });
            valores.values().removeIf(Objects::isNull);
        }
        return new LeituraResposta(m.getId(), m.getReceivedAt(), m.getDevice(), valores);
    }

    private static void validarTamanho(int tamanho) {
        if (tamanho < 1 || tamanho > TAMANHO_MAXIMO) {
            throw invalida("O limite deve estar entre 1 e " + TAMANHO_MAXIMO + ".");
        }
    }

    private static ResponseStatusException invalida(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }
}

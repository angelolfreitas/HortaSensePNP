package br.com.hortasense.alerta;

import br.com.hortasense.alerta.AlertaDtos.AlertaResposta;
import br.com.hortasense.alerta.AlertaDtos.NovaRegra;
import br.com.hortasense.alerta.AlertaDtos.RegraResposta;
import br.com.hortasense.dispositivo.Dispositivo;
import br.com.hortasense.dispositivo.DispositivoRepository;
import br.com.hortasense.dispositivo.Metrica;
import br.com.hortasense.dispositivo.TipoDado;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Regras de alerta por dispositivo e avaliação a cada leitura.
 * Um alerta abre quando uma leitura viola a regra e fecha quando uma leitura volta ao normal.
 */
@Service
@Transactional(readOnly = true)
public class AlertaService {

    private static final int LIMITE_LISTA = 200;

    private final RegraAlertaRepository regras;
    private final AlertaRepository alertas;
    private final DispositivoRepository dispositivos;

    public AlertaService(RegraAlertaRepository regras, AlertaRepository alertas,
                         DispositivoRepository dispositivos) {
        this.regras = regras;
        this.alertas = alertas;
        this.dispositivos = dispositivos;
    }

    public List<RegraResposta> listarRegras(String codigo) {
        List<RegraAlerta> lista = (codigo == null || codigo.isBlank())
                ? regras.findAllByOrderByIdAsc()
                : regras.findByDispositivoCodigoOrderByIdAsc(codigo);
        return lista.stream().map(RegraResposta::de).toList();
    }

    public List<AlertaResposta> listarAlertas(String codigo, Boolean ativo) {
        var pagina = PageRequest.of(0, LIMITE_LISTA);
        boolean porDispositivo = codigo != null && !codigo.isBlank();
        List<Alerta> lista;
        if (porDispositivo && ativo != null) {
            lista = alertas.findByDispositivoCodigoAndAtivoOrderByInicioDescIdDesc(codigo, ativo, pagina);
        } else if (porDispositivo) {
            lista = alertas.findByDispositivoCodigoOrderByInicioDescIdDesc(codigo, pagina);
        } else if (ativo != null) {
            lista = alertas.findByAtivoOrderByInicioDescIdDesc(ativo, pagina);
        } else {
            lista = alertas.findAllByOrderByInicioDescIdDesc(pagina);
        }
        return lista.stream().map(AlertaResposta::de).toList();
    }

    @Transactional
    public RegraResposta criarRegra(NovaRegra nova) {
        Dispositivo dispositivo = dispositivos.findByCodigo(nova.dispositivo())
                .filter(d -> d.getCodigo().equals(nova.dispositivo()))
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Dispositivo não cadastrado."));
        Metrica metrica = dispositivo.getTipo().getMetricas().stream()
                .filter(m -> m.getChave().equals(nova.metrica()))
                .findFirst()
                .orElseThrow(() -> erro(HttpStatus.BAD_REQUEST, "Métrica não cadastrada para este dispositivo."));
        if (metrica.getTipoDado() != TipoDado.NUMERO) {
            throw erro(HttpStatus.BAD_REQUEST, "Somente métricas numéricas aceitam regras.");
        }
        if (!Double.isFinite(nova.limite())) {
            throw erro(HttpStatus.BAD_REQUEST, "Limite inválido.");
        }
        boolean ativa = nova.ativa() == null || nova.ativa();
        RegraAlerta regra = regras.save(new RegraAlerta(dispositivo, metrica.getChave(), nova.operador(),
                nova.limite(), nova.nivel(), ativa));
        return RegraResposta.de(regra);
    }

    @Transactional
    public RegraResposta alterarRegra(Long id, boolean ativa) {
        RegraAlerta regra = buscarRegra(id);
        regra.definirAtiva(ativa);
        if (!ativa) {
            encerrarAbertos(regra.getId(), agora());
        }
        return RegraResposta.de(regra);
    }

    @Transactional
    public void excluirRegra(Long id) {
        RegraAlerta regra = buscarRegra(id);
        encerrarAbertos(regra.getId(), agora());
        regras.delete(regra);
    }

    /** Chamado a cada leitura gravada, na mesma transação. */
    @Transactional
    public void avaliar(Dispositivo dispositivo, Map<String, Object> valores, OffsetDateTime quando) {
        for (RegraAlerta regra : regras.findByDispositivoIdAndAtivaTrue(dispositivo.getId())) {
            if (!(valores.get(regra.getMetrica()) instanceof Number numero)) {
                continue; // leitura parcial: sem essa métrica, o estado do alerta não muda
            }
            double valor = numero.doubleValue();
            boolean violada = regra.getOperador().viola(valor, regra.getLimite());
            List<Alerta> abertos = alertas.findByRegraIdAndAtivoTrue(regra.getId());
            if (violada && abertos.isEmpty()) {
                alertas.save(new Alerta(regra.getId(), dispositivo, regra.getMetrica(), regra.getNivel(),
                        mensagem(dispositivo, regra, valor), quando));
            } else if (!violada) {
                abertos.forEach(a -> a.encerrar(quando));
            }
        }
    }

    private void encerrarAbertos(Long regraId, OffsetDateTime quando) {
        alertas.findByRegraIdAndAtivoTrue(regraId).forEach(a -> a.encerrar(quando));
    }

    private RegraAlerta buscarRegra(Long id) {
        return regras.findById(id).orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Regra não encontrada."));
    }

    private static String mensagem(Dispositivo dispositivo, RegraAlerta regra, double valor) {
        String rotulo = dispositivo.getTipo().getMetricas().stream()
                .filter(m -> m.getChave().equals(regra.getMetrica()))
                .map(Metrica::getRotulo)
                .findFirst().orElse(regra.getMetrica());
        String texto = rotulo + " " + regra.getOperador().getTexto() + " " + numero(regra.getLimite())
                + " (atual: " + numero(valor) + ")";
        return texto.length() <= 255 ? texto : texto.substring(0, 255);
    }

    private static String numero(double d) {
        return d == Math.rint(d) && Math.abs(d) < 1e15 ? String.valueOf((long) d) : String.valueOf(d);
    }

    private static OffsetDateTime agora() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }

    private static ResponseStatusException erro(HttpStatus status, String mensagem) {
        return new ResponseStatusException(status, mensagem);
    }
}

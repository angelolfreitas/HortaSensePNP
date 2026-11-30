package br.com.hortasense.dispositivo;

import br.com.hortasense.dispositivo.Dtos.DispositivoResposta;
import br.com.hortasense.dispositivo.Dtos.MetricaDto;
import br.com.hortasense.dispositivo.Dtos.NovoDispositivo;
import br.com.hortasense.dispositivo.Dtos.NovoTipo;
import br.com.hortasense.dispositivo.Dtos.TipoResposta;
import java.util.HashSet;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private final TipoDispositivoRepository tipos;
    private final DispositivoRepository dispositivos;

    public CatalogoService(TipoDispositivoRepository tipos, DispositivoRepository dispositivos) {
        this.tipos = tipos;
        this.dispositivos = dispositivos;
    }

    public List<TipoResposta> listarTipos() {
        return tipos.findAll(Sort.by("id")).stream().map(TipoResposta::de).toList();
    }

    public List<DispositivoResposta> listarDispositivos() {
        return dispositivos.findAll(Sort.by("id")).stream().map(DispositivoResposta::de).toList();
    }

    @Transactional
    public TipoResposta criarTipo(NovoTipo novo) {
        String nome = novo.nome().trim();
        if (tipos.existsByNome(nome)) {
            throw erro(HttpStatus.CONFLICT, "Já existe um tipo com esse nome.");
        }
        var chaves = new HashSet<String>();
        for (MetricaDto m : novo.metricas()) {
            if (!chaves.add(m.chave())) {
                throw erro(HttpStatus.BAD_REQUEST, "Chave de métrica repetida: " + m.chave());
            }
            if (!m.exibicao().aceita(m.tipoDado())) {
                throw erro(HttpStatus.BAD_REQUEST, "Exibição incompatível com o tipo de " + m.chave());
            }
            boolean temLimite = m.minimo() != null || m.maximo() != null;
            if (temLimite && m.tipoDado() != TipoDado.NUMERO) {
                throw erro(HttpStatus.BAD_REQUEST, "Somente números aceitam limites: " + m.chave());
            }
            if (m.minimo() != null && m.maximo() != null && m.minimo() > m.maximo()) {
                throw erro(HttpStatus.BAD_REQUEST, "Mínimo maior que o máximo: " + m.chave());
            }
        }
        List<Metrica> metricas = novo.metricas().stream()
                .map(m -> new Metrica(m.chave(), m.rotulo().trim(), m.unidade(), m.tipoDado(),
                        m.exibicao(), m.minimo(), m.maximo()))
                .toList();
        return TipoResposta.de(tipos.save(new TipoDispositivo(nome, metricas)));
    }

    @Transactional
    public DispositivoResposta criarDispositivo(NovoDispositivo novo) {
        if (dispositivos.existsByCodigo(novo.codigo())) {
            throw erro(HttpStatus.CONFLICT, "Já existe um dispositivo com esse código.");
        }
        TipoDispositivo tipo = tipos.findById(novo.tipoId())
                .orElseThrow(() -> erro(HttpStatus.BAD_REQUEST, "Tipo de dispositivo não encontrado."));
        return DispositivoResposta.de(
                dispositivos.save(new Dispositivo(novo.codigo(), novo.nome().trim(), tipo)));
    }

    private static ResponseStatusException erro(HttpStatus status, String mensagem) {
        return new ResponseStatusException(status, mensagem);
    }
}

package br.com.hortasense.medicao;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class MedicaoService {

    private static final int TAMANHO_MAXIMO = 1000;

    private final MedicaoRepository repository;

    private final String deviceDaHorta;

    public MedicaoService(MedicaoRepository repository, @Value("${app.mqtt.device}") String deviceDaHorta) {
        this.deviceDaHorta = deviceDaHorta;
        this.repository = repository;
    }

    public List<MedicaoResponse> ultimas(int limite) {
        validarTamanho(limite);
        return repository.buscarUltimasDaHorta(deviceDaHorta, PageRequest.of(0, limite))
                .map(MedicaoResponse::de)
                .getContent();
    }

    public PaginaMedicoes porPeriodo(OffsetDateTime inicio, OffsetDateTime fim, int pagina, int tamanho) {
        if (!inicio.isBefore(fim)) {
            throw erro("O horário final deve ser posterior ao inicial.");
        }
        if (pagina < 0) {
            throw erro("A página não pode ser negativa.");
        }
        validarTamanho(tamanho);
        Slice<Medicao> resultado = repository.buscarPeriodoDaHorta(
                deviceDaHorta, inicio, fim, PageRequest.of(pagina, tamanho));
        return new PaginaMedicoes(resultado.map(MedicaoResponse::de).getContent(),
                pagina, tamanho, resultado.hasNext());
    }

    private static void validarTamanho(int tamanho) {
        if (tamanho < 1 || tamanho > TAMANHO_MAXIMO) {
            throw erro("O limite deve estar entre 1 e " + TAMANHO_MAXIMO + ".");
        }
    }

    private static ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }
}

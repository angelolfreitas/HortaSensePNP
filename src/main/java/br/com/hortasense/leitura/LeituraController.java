package br.com.hortasense.leitura;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dispositivos/{codigo}/leituras")
public class LeituraController {

    public record NovaLeitura(@NotEmpty Map<String, Object> values) {
    }

    private final LeituraService service;

    public LeituraController(LeituraService service) {
        this.service = service;
    }

    /** Envio por HTTP, para testes e adaptadores. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('manager::write')")
    public LeituraResposta registrar(@PathVariable("codigo") String codigo,
                                     @Valid @RequestBody NovaLeitura leitura) {
        return service.registrar(codigo, leitura.values());
    }

    @GetMapping("/ultimas")
    @PreAuthorize("hasAuthority('user::read')")
    public List<LeituraResposta> ultimas(@PathVariable("codigo") String codigo,
                                         @RequestParam(name = "limite", defaultValue = "10") int limite) {
        return service.ultimas(codigo, limite);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('user::read')")
    public PaginaLeituras porPeriodo(
            @PathVariable("codigo") String codigo,
            @RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime inicio,
            @RequestParam("fim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fim,
            @RequestParam(name = "pagina", defaultValue = "0") int pagina,
            @RequestParam(name = "tamanho", defaultValue = "500") int tamanho) {
        return service.porPeriodo(codigo, inicio, fim, pagina, tamanho);
    }
}

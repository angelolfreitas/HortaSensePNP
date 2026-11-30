package br.com.hortasense.alerta;

import br.com.hortasense.alerta.AlertaDtos.AlertaResposta;
import br.com.hortasense.alerta.AlertaDtos.AlteracaoRegra;
import br.com.hortasense.alerta.AlertaDtos.NovaRegra;
import br.com.hortasense.alerta.AlertaDtos.RegraResposta;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AlertaController {

    private final AlertaService service;

    public AlertaController(AlertaService service) {
        this.service = service;
    }

    @GetMapping("/alertas")
    @PreAuthorize("hasAuthority('user::read')")
    public List<AlertaResposta> alertas(@RequestParam(name = "dispositivo", required = false) String dispositivo,
                                        @RequestParam(name = "ativo", required = false) Boolean ativo) {
        return service.listarAlertas(dispositivo, ativo);
    }

    @GetMapping("/regras-alerta")
    @PreAuthorize("hasAuthority('user::read')")
    public List<RegraResposta> regras(@RequestParam(name = "dispositivo", required = false) String dispositivo) {
        return service.listarRegras(dispositivo);
    }

    @PostMapping("/regras-alerta")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('manager::write')")
    public RegraResposta criar(@Valid @RequestBody NovaRegra nova) {
        return service.criarRegra(nova);
    }

    @PatchMapping("/regras-alerta/{id}")
    @PreAuthorize("hasAuthority('manager::write')")
    public RegraResposta alterar(@PathVariable("id") Long id, @Valid @RequestBody AlteracaoRegra alteracao) {
        return service.alterarRegra(id, alteracao.ativa());
    }

    @DeleteMapping("/regras-alerta/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('manager::delete')")
    public void excluir(@PathVariable("id") Long id) {
        service.excluirRegra(id);
    }
}

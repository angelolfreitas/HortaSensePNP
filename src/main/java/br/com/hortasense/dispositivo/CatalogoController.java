package br.com.hortasense.dispositivo;

import br.com.hortasense.dispositivo.Dtos.DispositivoResposta;
import br.com.hortasense.dispositivo.Dtos.NovoDispositivo;
import br.com.hortasense.dispositivo.Dtos.NovoTipo;
import br.com.hortasense.dispositivo.Dtos.TipoResposta;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping("/tipos-dispositivo")
    @PreAuthorize("hasAuthority('user::read')")
    public List<TipoResposta> tipos() {
        return service.listarTipos();
    }

    @PostMapping("/tipos-dispositivo")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('manager::write')")
    public TipoResposta criarTipo(@Valid @RequestBody NovoTipo novo) {
        return service.criarTipo(novo);
    }

    @GetMapping("/dispositivos")
    @PreAuthorize("hasAuthority('user::read')")
    public List<DispositivoResposta> dispositivos() {
        return service.listarDispositivos();
    }

    @PostMapping("/dispositivos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('manager::write')")
    public DispositivoResposta criarDispositivo(@Valid @RequestBody NovoDispositivo novo) {
        return service.criarDispositivo(novo);
    }
}

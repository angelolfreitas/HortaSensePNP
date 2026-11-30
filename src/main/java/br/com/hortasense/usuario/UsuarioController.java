package br.com.hortasense.usuario;

import br.com.hortasense.security.Role;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    public record NovoUsuario(@NotBlank @Size(max = 100) String nome,
                              @NotBlank @Email @Size(max = 254) String email,
                              @NotBlank String senha,
                              @NotNull Role role) {
    }

    public record UsuarioCriado(Long id, String nome, String email, Role role) {
    }

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('admin::write')")
    public UsuarioCriado criar(@Valid @RequestBody NovoUsuario novo) {
        Usuario u = service.criar(novo.nome(), novo.email(), novo.senha(), novo.role());
        return new UsuarioCriado(u.getId(), u.getNome(), u.getEmail(), u.getRole());
    }
}

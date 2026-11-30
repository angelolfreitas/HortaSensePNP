package br.com.hortasense.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record Login(@NotBlank String email, @NotBlank String senha) {
    }

    // Sem campo "role": quem se cadastra não escolhe as próprias permissões.
    public record Cadastro(@NotBlank @Size(max = 100) String nome,
                           @NotBlank @Email @Size(max = 254) String email,
                           @NotBlank String senha) {
    }

    public record Refresh(@NotBlank @JsonProperty("refresh_token") String refreshToken) {
    }

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse registrar(@Valid @RequestBody Cadastro cadastro) {
        return service.registrar(cadastro.nome(), cadastro.email(), cadastro.senha());
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody Login login) {
        return service.login(login.email(), login.senha());
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody Refresh dados) {
        return service.renovar(dados.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody Refresh dados) {
        service.sair(dados.refreshToken());
    }
}

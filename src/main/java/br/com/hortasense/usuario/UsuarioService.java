package br.com.hortasense.usuario;

import br.com.hortasense.security.Role;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public Usuario criar(String nome, String email, String senha, Role role) {
        int bytes = senha.getBytes(StandardCharsets.UTF_8).length;
        if (senha.length() < 8 || bytes > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A senha deve ter no mínimo 8 caracteres e no máximo 72 bytes.");
        }
        String normalizado = normalizarEmail(email);
        if (repository.existsByEmail(normalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }
        return repository.save(new Usuario(nome.trim(), normalizado, encoder.encode(senha), role));
    }
}

package br.com.hortasense.usuario;

import br.com.hortasense.security.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Cria o primeiro administrador quando a tabela de usuários está vazia. */
@Component
public class AdminInicial implements ApplicationRunner {

    private final UsuarioRepository repository;
    private final UsuarioService service;
    private final String email;
    private final String senha;

    public AdminInicial(UsuarioRepository repository, UsuarioService service,
                        @Value("${app.admin.email:}") String email,
                        @Value("${app.admin.password:}") String senha) {
        this.repository = repository;
        this.service = service;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        if (email.isBlank() || senha.isBlank()) {
            throw new IllegalStateException("Primeira execução: defina ADMIN_EMAIL e ADMIN_PASSWORD.");
        }
        service.criar("Administrador", email, senha, Role.ADMIN);
    }
}

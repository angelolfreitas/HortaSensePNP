package br.com.hortasense.auth;

import br.com.hortasense.security.Role;
import br.com.hortasense.security.SecurityConfig;
import br.com.hortasense.usuario.Usuario;
import br.com.hortasense.usuario.UsuarioRepository;
import br.com.hortasense.usuario.UsuarioService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class AuthService {

    private static final Duration VALIDADE_ACESSO = Duration.ofMinutes(15);
    private static final Duration VALIDADE_REFRESH = Duration.ofDays(7);

    private final UsuarioRepository usuarios;
    private final UsuarioService usuarioService;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final SecureRandom random = new SecureRandom();
    private final String hashFalso;

    public AuthService(UsuarioRepository usuarios, UsuarioService usuarioService,
                       RefreshTokenRepository refreshTokens,
                       PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
        this.usuarios = usuarios;
        this.usuarioService = usuarioService;
        this.refreshTokens = refreshTokens;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.hashFalso = passwordEncoder.encode("senha-que-nao-pertence-a-ninguem");
    }

    /** Cadastro aberto: cria sempre com a role USER e já inicia a sessão. */
    public TokenResponse registrar(String nome, String email, String senha) {
        return emitir(usuarioService.criar(nome, email, senha, Role.USER));
    }

    public TokenResponse login(String email, String senha) {
        Usuario usuario = usuarios.findByEmail(UsuarioService.normalizarEmail(email)).orElse(null);
        // Compara mesmo sem usuário, para não revelar pelo tempo quais e-mails existem.
        boolean senhaOk = passwordEncoder.matches(senha, usuario == null ? hashFalso : usuario.getSenhaHash());
        if (usuario == null || !senhaOk || !usuario.isAtivo()) {
            throw naoAutorizado("E-mail ou senha inválidos.");
        }
        return emitir(usuario);
    }

    /** Cada refresh token vale uma única vez (rotação). */
    public TokenResponse renovar(String refreshToken) {
        String hash = hash(refreshToken);
        RefreshToken salvo = refreshTokens.findByTokenHash(hash)
                .orElseThrow(() -> naoAutorizado("Sessão inválida."));
        Usuario usuario = salvo.getUsuario();
        boolean valido = salvo.getExpiraEm().isAfter(Instant.now()) && usuario.isAtivo();
        if (!valido || refreshTokens.apagarPorHash(hash) != 1) {
            throw naoAutorizado("Sessão expirada.");
        }
        return emitir(usuario);
    }

    public void sair(String refreshToken) {
        refreshTokens.apagarPorHash(hash(refreshToken));
    }

    private TokenResponse emitir(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(SecurityConfig.EMISSOR)
                .subject(usuario.getEmail())
                .issuedAt(agora)
                .expiresAt(agora.plus(VALIDADE_ACESSO))
                .build();
        String acesso = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        // No banco fica só o hash do refresh token.
        refreshTokens.save(new RefreshToken(hash(refresh), usuario, agora.plus(VALIDADE_REFRESH)));

        return new TokenResponse(acesso, refresh, "Bearer", VALIDADE_ACESSO.toSeconds(),
                usuario.getNome(), usuario.getRole().name());
    }

    private static String hash(String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static ResponseStatusException naoAutorizado(String mensagem) {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, mensagem);
    }
}

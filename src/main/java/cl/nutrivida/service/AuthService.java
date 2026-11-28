package cl.nutrivida.service;

import cl.nutrivida.dto.AuthResponse;
import cl.nutrivida.model.RefreshToken;
import cl.nutrivida.model.Rol;
import cl.nutrivida.model.Usuario;
import cl.nutrivida.repository.RefreshTokenRepository;
import cl.nutrivida.repository.UsuarioRepository;
import cl.nutrivida.security.TokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final long refreshDays;

    public AuthService(UsuarioRepository usuarioRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService,
                       @Value("${app.jwt.refresh-days}") long refreshDays) {
        this.usuarioRepository = usuarioRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.refreshDays = refreshDays;
    }

    @Transactional
    public AuthResponse login(String username, String password) {
        Usuario usuario = usuarioRepository.findByUsername(username.trim().toLowerCase(java.util.Locale.ROOT))
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                // Mismo mensaje si falla el usuario o la contraseña: no revela cuál existe
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos"));
        return emitirTokens(usuario);
    }

    private AuthResponse emitirTokens(Usuario usuario) {
        String accessToken = tokenService.generarAccessToken(usuario);
        RefreshToken refresh = refreshTokenRepository.save(new RefreshToken(
                UUID.randomUUID().toString(), usuario, Instant.now().plus(refreshDays, ChronoUnit.DAYS)));
        return new AuthResponse(accessToken, refresh.getToken(), usuario.getUsername(), usuario.getRol().name());
    }
}

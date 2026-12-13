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
                .filter(Usuario::isActivo)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                // Mismo mensaje si falla el usuario o la contraseña: no revela cuál existe
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos"));
        return emitirTokens(usuario);
    }

    @Transactional
    public AuthResponse registrar(String username, String password) {
        username = username.trim().toLowerCase(java.util.Locale.ROOT);
        if (usuarioRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El nombre de usuario ya existe");
        }
        Usuario usuario = usuarioRepository.save(
                new Usuario(username, passwordEncoder.encode(password), Rol.Cliente));
        usuario.setNombre(username.substring(0, username.indexOf('@')));
        usuario.setApellidos("");
        return emitirTokens(usuario);
    }

    // Renovación con rotación: el refresh token usado se elimina y se entrega uno nuevo.
    // noRollbackFor: si el token expiró, igual se confirma su eliminación antes de responder 401.
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public AuthResponse renovar(String refreshToken) {
        RefreshToken actual = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token inválido"));
        refreshTokenRepository.delete(actual);
        if (actual.getExpiraEn().isBefore(Instant.now()) || !actual.getUsuario().isActivo()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token inválido o expirado");
        }
        return emitirTokens(actual.getUsuario());
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken).ifPresent(refreshTokenRepository::delete);
    }

    private AuthResponse emitirTokens(Usuario usuario) {
        String accessToken = tokenService.generarAccessToken(usuario);
        RefreshToken refresh = refreshTokenRepository.save(new RefreshToken(
                UUID.randomUUID().toString(), usuario, Instant.now().plus(refreshDays, ChronoUnit.DAYS)));
        return new AuthResponse(accessToken, refresh.getToken(), usuario.getUsername(), usuario.getRol().name());
    }
}

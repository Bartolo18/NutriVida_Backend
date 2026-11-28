package cl.nutrivida.controller;

import cl.nutrivida.dto.AuthResponse;
import cl.nutrivida.dto.LoginRequest;
import cl.nutrivida.dto.RefreshRequest;
import cl.nutrivida.dto.RegistroRequest;
import cl.nutrivida.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login, registro, renovación y cierre de sesión")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener tokens")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.username(), request.password());
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar un usuario con rol CLIENTE")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.registrar(request.username(), request.password()));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el token de acceso usando el refresh token")
    public AuthResponse renovar(@Valid @RequestBody RefreshRequest request) {
        return authService.renovar(request.refreshToken());
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión (invalida el refresh token)")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }
}

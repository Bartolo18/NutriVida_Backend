package cl.nutrivida.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank @jakarta.validation.constraints.Email @jakarta.validation.constraints.Pattern(regexp = "(?i).+@(duoc[.]cl|profesor[.]duoc[.]cl|gmail[.]com)") @Size(max = 100) String username,
        @NotBlank @Size(min = 8, max = 64, message = "La contraseña debe tener al menos 8 caracteres") String password) {
}

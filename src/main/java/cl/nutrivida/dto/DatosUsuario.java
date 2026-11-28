package cl.nutrivida.dto;

import cl.nutrivida.model.Rol;
import jakarta.validation.constraints.*;

public record DatosUsuario(
        @NotBlank @Size(max = 50) @Pattern(regexp = "(?=.*\\p{L})[\\p{L}\\p{M} -]+") String nombre,
        @NotBlank @Size(max = 100) @Pattern(regexp = "(?=.*\\p{L})[\\p{L}\\p{M} -]+") String apellidos,
        @NotBlank @Email @Size(max = 100) @Pattern(regexp = "(?i).+@(duoc[.]cl|profesor[.]duoc[.]cl|gmail[.]com)") String correo,
        @NotNull Rol perfil,
        @Size(min = 8, max = 64) String clave) {
}

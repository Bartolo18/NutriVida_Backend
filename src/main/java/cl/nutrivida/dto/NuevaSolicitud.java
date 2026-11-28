package cl.nutrivida.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record NuevaSolicitud(
        @NotBlank @Size(max = 100) @Pattern(regexp = "(?=.*\\p{L})[\\p{L}\\p{M} -]+") String nombre,
        @NotBlank @Email @Size(max = 100) @Pattern(regexp = "(?i).+@(duoc[.]cl|profesor[.]duoc[.]cl|gmail[.]com)") String correo,
        @NotBlank String codigoProducto,
        @NotNull @Future LocalDate fecha,
        @NotBlank @Pattern(regexp = "Mañana|Tarde") String jornada) {
}

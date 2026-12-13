package cl.nutrivida.dto;

import cl.nutrivida.model.EstadoSolicitud;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoSolicitud(@NotNull EstadoSolicitud estado) {
}

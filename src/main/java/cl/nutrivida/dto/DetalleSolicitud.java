package cl.nutrivida.dto;

import cl.nutrivida.model.Solicitud;
import java.time.LocalDate;

public record DetalleSolicitud(Long id, String servicio, String nombre, String correo,
                                LocalDate fecha, String jornada, String estado) {
    public static DetalleSolicitud de(Solicitud s) {
        return new DetalleSolicitud(s.id, s.servicio, s.nombre, s.correo, s.fecha, s.jornada, s.estado);
    }
}

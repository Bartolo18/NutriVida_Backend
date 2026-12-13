package cl.nutrivida.dto;

import cl.nutrivida.model.Solicitud;
import java.time.LocalDate;

public record DetalleSolicitud(Long id, String codigoProducto, String servicio, String nombre, String correo,
                                LocalDate fecha, String jornada, String estado) {
    public static DetalleSolicitud de(Solicitud s) {
        return new DetalleSolicitud(s.id, s.producto == null ? null : s.producto.getCodigo(),
                s.servicio, s.nombre, s.correo, s.fecha, s.jornada, s.estado);
    }
}

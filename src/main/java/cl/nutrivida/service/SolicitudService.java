package cl.nutrivida.service;

import cl.nutrivida.dto.*;
import cl.nutrivida.model.Solicitud;
import cl.nutrivida.repository.SolicitudRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class SolicitudService {
    private final SolicitudRepository solicitudes;
    private final ProductoService productos;

    public SolicitudService(SolicitudRepository solicitudes, ProductoService productos) {
        this.solicitudes = solicitudes;
        this.productos = productos;
    }

    public DetalleSolicitud registrar(NuevaSolicitud datos) {
        Solicitud solicitud = new Solicitud();
        solicitud.producto = productos.buscar(datos.codigoProducto());
        if (solicitud.producto.stock == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta atención ya no tiene cupos disponibles.");
        }
        solicitud.servicio = solicitud.producto.nombre;
        solicitud.nombre = datos.nombre().trim();
        solicitud.correo = datos.correo().trim();
        solicitud.fecha = datos.fecha();
        solicitud.jornada = datos.jornada();
        return DetalleSolicitud.de(solicitudes.save(solicitud));
    }

    public List<DetalleSolicitud> listar() {
        return solicitudes.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(DetalleSolicitud::de).toList();
    }

    public DetalleSolicitud buscar(Long id) {
        return solicitudes.findById(id).map(DetalleSolicitud::de)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud inexistente"));
    }
}

package cl.nutrivida.service;

import cl.nutrivida.dto.*;
import cl.nutrivida.model.*;
import cl.nutrivida.repository.SolicitudRepository;
import cl.nutrivida.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class SolicitudService {
    private final SolicitudRepository solicitudes;
    private final ProductoService productos;
    private final UsuarioRepository usuarios;

    public SolicitudService(SolicitudRepository solicitudes, ProductoService productos, UsuarioRepository usuarios) {
        this.solicitudes = solicitudes;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    public DetalleSolicitud registrar(NuevaSolicitud datos, String username) {
        Solicitud solicitud = new Solicitud();
        if (username != null) {
            Usuario usuario = usuarios.findByUsername(username).filter(Usuario::isActivo)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no válida"));
            if (usuario.getRol() == Rol.Vendedor) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El vendedor solo puede consultar solicitudes");
            }
            if (usuario.getRol() == Rol.Cliente) solicitud.usuario = usuario;
        }
        Producto producto = productos.buscarParaCupos(datos.codigoProducto());
        reservar(producto);
        solicitud.cupoReservado = true;
        asignar(solicitud, producto, datos);
        return DetalleSolicitud.de(solicitudes.save(solicitud));
    }

    public DetalleSolicitud editar(Long id, NuevaSolicitud datos) {
        Solicitud solicitud = obtenerParaCambio(id);
        if (!EstadoSolicitud.Pendiente.name().equals(solicitud.estado)) {
            throw conflicto("Solo se pueden editar solicitudes pendientes");
        }
        String anterior = solicitud.producto == null ? null : solicitud.producto.getCodigo();
        String nuevo = datos.codigoProducto().toUpperCase(Locale.ROOT);
        if (nuevo.equals(anterior) && solicitud.tieneReserva()) {
            asignar(solicitud, productos.buscarParaCupos(nuevo), datos);
        } else {
            Producto nuevoProducto;
            if (solicitud.tieneReserva() && anterior != null && anterior.compareTo(nuevo) < 0) {
                Producto anteriorProducto = productos.buscarParaCupos(anterior);
                nuevoProducto = productos.buscarParaCupos(nuevo);
                reservar(nuevoProducto);
                liberar(anteriorProducto);
            } else {
                nuevoProducto = productos.buscarParaCupos(nuevo);
                reservar(nuevoProducto);
                devolverCupo(solicitud);
            }
            solicitud.cupoReservado = true;
            asignar(solicitud, nuevoProducto, datos);
        }
        return DetalleSolicitud.de(solicitud);
    }

    public DetalleSolicitud cambiarEstado(Long id, EstadoSolicitud destino) {
        Solicitud solicitud = obtenerParaCambio(id);
        EstadoSolicitud origen = EstadoSolicitud.valueOf(solicitud.estado);
        if (origen == destino) return DetalleSolicitud.de(solicitud);
        boolean permitido = origen == EstadoSolicitud.Pendiente && destino != EstadoSolicitud.Pendiente
                || origen == EstadoSolicitud.Confirmada && destino == EstadoSolicitud.Cancelada;
        if (!permitido) throw conflicto("El cambio de estado no está permitido");
        if (destino == EstadoSolicitud.Confirmada && !solicitud.tieneReserva()) {
            if (solicitud.producto == null) throw conflicto("La atención de esta solicitud fue eliminada");
            reservar(productos.buscarParaCupos(solicitud.producto.getCodigo()));
            solicitud.cupoReservado = true;
        }
        if (destino == EstadoSolicitud.Rechazada || destino == EstadoSolicitud.Cancelada) devolverCupo(solicitud);
        solicitud.estado = destino.name();
        return DetalleSolicitud.de(solicitud);
    }

    public void eliminar(Long id) {
        Solicitud solicitud = obtenerParaCambio(id);
        devolverCupo(solicitud);
        solicitudes.delete(solicitud);
    }

    public List<DetalleSolicitud> listar() {
        return solicitudes.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(DetalleSolicitud::de).toList();
    }

    public DetalleSolicitud buscar(Long id) {
        return solicitudes.findById(id).map(DetalleSolicitud::de)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud inexistente"));
    }

    public List<DetalleSolicitud> propias(String username) {
        return solicitudes.findAllByUsuario_UsernameOrderByIdDesc(username).stream().map(DetalleSolicitud::de).toList();
    }

    public DetalleSolicitud propia(Long id, String username) {
        return solicitudes.findByIdAndUsuario_Username(id, username).map(DetalleSolicitud::de)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud inexistente"));
    }

    private Solicitud obtenerParaCambio(Long id) {
        return solicitudes.buscarConBloqueo(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud inexistente"));
    }

    private void asignar(Solicitud solicitud, Producto producto, NuevaSolicitud datos) {
        solicitud.producto = producto;
        solicitud.servicio = producto.getNombre();
        solicitud.nombre = datos.nombre().trim();
        solicitud.correo = solicitud.usuario == null
                ? datos.correo().trim() : solicitud.usuario.getUsername();
        solicitud.fecha = datos.fecha();
        solicitud.jornada = datos.jornada();
    }

    private void reservar(Producto producto) {
        int stock = producto.getStock();
        if (stock <= 0) throw conflicto("Esta atención ya no tiene cupos disponibles");
        producto.setStock(stock - 1);
    }

    private void liberar(Producto producto) {
        int stock = producto.getStock();
        if (stock == Integer.MAX_VALUE) throw conflicto("El stock alcanzó el máximo permitido");
        producto.setStock(stock + 1);
    }

    private void devolverCupo(Solicitud solicitud) {
        if (!solicitud.tieneReserva()) return;
        if (solicitud.producto != null) liberar(productos.buscarParaCupos(solicitud.producto.getCodigo()));
        solicitud.cupoReservado = false;
    }

    private ResponseStatusException conflicto(String detalle) {
        return new ResponseStatusException(HttpStatus.CONFLICT, detalle);
    }
}

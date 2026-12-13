package cl.nutrivida.controller;

import cl.nutrivida.dto.*;
import cl.nutrivida.service.SolicitudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/solicitudes")
@Tag(name = "Solicitudes", description = "Reservas, cupos y consulta de solicitudes por perfil")
public class SolicitudController {
    private final SolicitudService solicitudes;

    public SolicitudController(SolicitudService solicitudes) {
        this.solicitudes = solicitudes;
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una solicitud", description = "Descuenta un cupo. Las solicitudes del cliente se vinculan a su cuenta.")
    public DetalleSolicitud crear(@Valid @RequestBody NuevaSolicitud datos, Principal actual) {
        return solicitudes.registrar(datos, actual == null ? null : actual.getName());
    }

    @GetMapping
    @Operation(summary = "Listar solicitudes", description = "Disponible para administración y ventas.")
    public List<DetalleSolicitud> listar() { return solicitudes.listar(); }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una solicitud", description = "Disponible para administración y ventas.")
    public DetalleSolicitud buscar(@PathVariable Long id) { return solicitudes.buscar(id); }

    @GetMapping("/mias")
    @Operation(summary = "Listar mis solicitudes", description = "Solo devuelve solicitudes asociadas al cliente autenticado.")
    public List<DetalleSolicitud> propias(Principal actual) { return solicitudes.propias(actual.getName()); }

    @GetMapping("/mias/{id}")
    @Operation(summary = "Consultar una solicitud propia", description = "Comprueba la propiedad antes de devolver el detalle.")
    public DetalleSolicitud propia(@PathVariable Long id, Principal actual) {
        return solicitudes.propia(id, actual.getName());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una solicitud pendiente", description = "Solo administradores. Si cambia la atención, traslada la reserva.")
    public DetalleSolicitud editar(@PathVariable Long id, @Valid @RequestBody NuevaSolicitud datos) {
        return solicitudes.editar(id, datos);
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Confirmar, rechazar o cancelar", description = "Solo administradores. Rechazar o cancelar devuelve el cupo una sola vez.")
    public DetalleSolicitud cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoSolicitud cambio) {
        return solicitudes.cambiarEstado(id, cambio.estado());
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una solicitud", description = "Solo administradores. Devuelve el cupo si seguía reservado.")
    public void eliminar(@PathVariable Long id) { solicitudes.eliminar(id); }
}

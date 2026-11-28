package cl.nutrivida.controller;

import cl.nutrivida.dto.*;
import cl.nutrivida.service.SolicitudService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/solicitudes")
public class SolicitudController {
    private final SolicitudService solicitudes;

    public SolicitudController(SolicitudService solicitudes) {
        this.solicitudes = solicitudes;
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public DetalleSolicitud crear(@Valid @RequestBody NuevaSolicitud datos) {
        return solicitudes.registrar(datos);
    }

    @GetMapping
    public List<DetalleSolicitud> listar() { return solicitudes.listar(); }

    @GetMapping("/{id}")
    public DetalleSolicitud buscar(@PathVariable Long id) { return solicitudes.buscar(id); }
}

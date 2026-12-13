package cl.nutrivida.controller;

import cl.nutrivida.dto.*;
import cl.nutrivida.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Gestión de cuentas reservada al administrador")
public class UsuarioController {
    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    @Operation(summary = "Listar cuentas", description = "Incluye el perfil y el estado de cada cuenta.")
    public List<VistaUsuario> listar() { return usuarios.listar(); }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una cuenta", description = "Devuelve los datos visibles de un usuario por ID.")
    public VistaUsuario buscar(@PathVariable Long id) { return usuarios.buscar(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una cuenta", description = "El administrador asigna el perfil.")
    public VistaUsuario crear(@Valid @RequestBody DatosUsuario datos) { return usuarios.crear(datos); }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una cuenta", description = "Los cambios de acceso invalidan sus sesiones anteriores.")
    public VistaUsuario editar(@PathVariable Long id, @Valid @RequestBody DatosUsuario datos, Principal actual) {
        return usuarios.editar(id, datos, actual.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desactivar una cuenta", description = "Invalida su acceso y conserva el historial de solicitudes.")
    public void desactivar(@PathVariable Long id, Principal actual) {
        usuarios.desactivar(id, actual.getName());
    }
}

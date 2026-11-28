package cl.nutrivida.controller;

import cl.nutrivida.dto.*;
import cl.nutrivida.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {
    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    public List<VistaUsuario> listar() { return usuarios.listar(); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public VistaUsuario crear(@Valid @RequestBody DatosUsuario datos) { return usuarios.crear(datos); }

    @PutMapping("/{id}")
    public VistaUsuario editar(@PathVariable Long id, @Valid @RequestBody DatosUsuario datos, Principal actual) {
        return usuarios.editar(id, datos, actual.getName());
    }
}

package cl.nutrivida.service;

import cl.nutrivida.dto.*;
import cl.nutrivida.model.Usuario;
import cl.nutrivida.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final RefreshTokenRepository tokens;
    private final PasswordEncoder claves;

    public UsuarioService(UsuarioRepository usuarios, RefreshTokenRepository tokens, PasswordEncoder claves) {
        this.usuarios = usuarios;
        this.tokens = tokens;
        this.claves = claves;
    }

    public List<VistaUsuario> listar() {
        return usuarios.findAll().stream().map(VistaUsuario::de).toList();
    }

    public VistaUsuario crear(DatosUsuario datos) {
        if (datos.clave() == null || datos.clave().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se requiere una contraseña");
        }
        return guardar(new Usuario(), datos);
    }

    public VistaUsuario editar(Long id, DatosUsuario datos, String quienEdita) {
        Usuario usuario = usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario inexistente"));
        boolean cambiaAcceso = !usuario.getUsername().equalsIgnoreCase(datos.correo())
                || usuario.getRol() != datos.perfil() || datos.clave() != null;
        if (cambiaAcceso && usuario.getUsername().equals(quienEdita)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Otro administrador debe cambiar tu acceso");
        }
        if (cambiaAcceso) {
            usuario.cambiarRevision();
            tokens.deleteByUsuario(usuario);
        }
        return guardar(usuario, datos);
    }

    private VistaUsuario guardar(Usuario usuario, DatosUsuario datos) {
        String correo = datos.correo().trim().toLowerCase(Locale.ROOT);
        if (usuarios.findByUsername(correo).filter(otro -> !otro.getId().equals(usuario.getId())).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setUsername(correo);
        usuario.setRol(datos.perfil());
        if (datos.clave() != null) usuario.setPassword(claves.encode(datos.clave()));
        return VistaUsuario.de(usuarios.save(usuario));
    }
}

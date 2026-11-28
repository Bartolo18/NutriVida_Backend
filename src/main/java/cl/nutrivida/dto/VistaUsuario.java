package cl.nutrivida.dto;

import cl.nutrivida.model.*;

public record VistaUsuario(Long id, String nombre, String apellidos, String correo, Rol perfil) {
    public static VistaUsuario de(Usuario usuario) {
        return new VistaUsuario(usuario.getId(), usuario.getNombre(), usuario.getApellidos(),
                usuario.getUsername(), usuario.getRol());
    }
}

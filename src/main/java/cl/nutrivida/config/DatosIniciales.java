package cl.nutrivida.config;

import cl.nutrivida.model.*;
import cl.nutrivida.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import java.io.InputStream;

@Component
public class DatosIniciales implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder claves;
    private final EntityManager entidades;
    private final ObjectMapper json;

    public DatosIniciales(UsuarioRepository usuarios, PasswordEncoder claves, EntityManager entidades, ObjectMapper json) {
        this.usuarios = usuarios;
        this.claves = claves;
        this.entidades = entidades;
        this.json = json;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (usuarios.count() > 0) return;
        crearCuenta("Camila", "Soto", "admin@duoc.cl", Rol.Administrador);
        crearCuenta("Diego", "Rojas", "vendedor@duoc.cl", Rol.Vendedor);
        crearCuenta("Andrea", "Muñoz", "cliente@gmail.com", Rol.Cliente);
        try (InputStream archivo = new ClassPathResource("catalogo.json").getInputStream()) {
            for (Producto producto : json.readValue(archivo, Producto[].class)) {
                entidades.persist(producto);
            }
        }
    }

    private void crearCuenta(String nombre, String apellidos, String correo, Rol rol) {
        Usuario usuario = new Usuario(correo, claves.encode("nutrivida"), rol);
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuarios.save(usuario);
    }
}

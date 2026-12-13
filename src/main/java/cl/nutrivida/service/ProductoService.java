package cl.nutrivida.service;

import cl.nutrivida.model.Producto;
import cl.nutrivida.repository.ProductoRepository;
import cl.nutrivida.repository.SolicitudRepository;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ProductoService {
    private final ProductoRepository productos;
    private final EntityManager entityManager;
    private final SolicitudRepository solicitudes;

    public ProductoService(ProductoRepository productos, EntityManager entityManager, SolicitudRepository solicitudes) {
        this.productos = productos;
        this.entityManager = entityManager;
        this.solicitudes = solicitudes;
    }

    public List<Producto> listar() {
        return productos.findAll(Sort.by("codigo"));
    }

    public Producto buscar(String codigo) {
        return productos.findById(codigo.toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto inexistente"));
    }

    public Producto crear(Producto nuevo) {
        nuevo.normalizar();

        if (productos.existsById(nuevo.codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese código ya existe");
        }

        entityManager.persist(nuevo);
        return nuevo;
    }

    public Producto actualizar(String codigo, Producto cambios) {
        Producto actual = buscarParaCupos(codigo);
        cambios.normalizar();

        if (!actual.codigo.equals(cambios.codigo)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El código no se puede cambiar");
        }

        return productos.save(cambios);
    }

    public void eliminar(String codigo) {
        Producto producto = buscarParaCupos(codigo);
        if (solicitudes.existsByProducto_CodigoAndCupoReservadoTrue(producto.codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El producto aún tiene reservas vigentes");
        }
        productos.delete(producto);
    }

    public Producto buscarParaCupos(String codigo) {
        return productos.buscarConBloqueo(codigo.toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto inexistente"));
    }
}

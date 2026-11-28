package cl.nutrivida.service;

import cl.nutrivida.model.Producto;
import cl.nutrivida.repository.ProductoRepository;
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

    public ProductoService(ProductoRepository productos, EntityManager entityManager) {
        this.productos = productos;
        this.entityManager = entityManager;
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
}
package cl.nutrivida.service;

import cl.nutrivida.model.Producto;
import cl.nutrivida.repository.ProductoRepository;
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

    public ProductoService(ProductoRepository productos) {
        this.productos = productos;
    }

    public List<Producto> listar() {
        return productos.findAll(Sort.by("codigo"));
    }

    public Producto buscar(String codigo) {
        return productos.findById(codigo.toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto inexistente"));
    }
}
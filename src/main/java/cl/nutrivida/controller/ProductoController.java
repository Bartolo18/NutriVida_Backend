package cl.nutrivida.controller;

import cl.nutrivida.model.Producto;
import cl.nutrivida.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {
    private final ProductoService productos;

    public ProductoController(ProductoService productos) {
        this.productos = productos;
    }

    @GetMapping
    public List<Producto> listar() {
        return productos.listar();
    }

    @GetMapping("/{codigo}")
    public Producto buscar(@PathVariable("codigo") String codigo) {
        return productos.buscar(codigo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@Valid @RequestBody Producto producto) {
        return productos.crear(producto);
    }

    @PutMapping("/{codigo}")
    public Producto actualizar(@PathVariable("codigo") String codigo,
                               @Valid @RequestBody Producto producto) {
        return productos.actualizar(codigo, producto);
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable("codigo") String codigo) {
        productos.eliminar(codigo);
    }
}
package cl.nutrivida.controller;

import cl.nutrivida.model.Producto;
import cl.nutrivida.service.ProductoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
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
}
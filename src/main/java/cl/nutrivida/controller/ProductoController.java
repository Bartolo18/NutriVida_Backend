package cl.nutrivida.controller;

import cl.nutrivida.dto.ProductoDto;
import cl.nutrivida.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Productos", description = "Catálogo público y administración de las atenciones")
public class ProductoController {
    private final ProductoService productos;

    public ProductoController(ProductoService productos) {
        this.productos = productos;
    }

    @GetMapping
    @Operation(summary = "Consultar el catálogo", description = "Devuelve los datos públicos y los cupos disponibles.")
    public List<ProductoDto> listar() {
        return productos.listar().stream().map(ProductoDto::de).toList();
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Consultar un producto por código", description = "Devuelve una atención individual del catálogo.")
    public ProductoDto buscar(@PathVariable("codigo") String codigo) {
        return ProductoDto.de(productos.buscar(codigo));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un producto", description = "Solo administradores. Valida código, categoría, precio y cupos.")
    public ProductoDto crear(@Valid @RequestBody ProductoDto producto) {
        return ProductoDto.de(productos.crear(producto.aEntidad()));
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Actualizar un producto", description = "Solo administradores. Mantiene el código original.")
    public ProductoDto actualizar(@PathVariable("codigo") String codigo,
                                  @Valid @RequestBody ProductoDto producto) {
        return ProductoDto.de(productos.actualizar(codigo, producto.aEntidad()));
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un producto", description = "Solo administradores. El producto debe estar libre de reservas vigentes.")
    public void eliminar(@PathVariable("codigo") String codigo) {
        productos.eliminar(codigo);
    }
}

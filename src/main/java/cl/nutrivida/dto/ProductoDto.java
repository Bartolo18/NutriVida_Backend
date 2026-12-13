package cl.nutrivida.dto;

import cl.nutrivida.model.Producto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoDto(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{3,30}") String codigo,
        @NotBlank @Size(max = 100) String nombre,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal precio,
        @NotNull @PositiveOrZero Integer stock,
        @NotBlank @Pattern(regexp = "consultas|planes|evaluaciones|talleres") String grupo,
        @Size(max = 250) String modalidad,
        @Size(max = 1500) String descripcion,
        @Size(max = 200) String imagen,
        @Size(max = 250) String alt) {

    public static ProductoDto de(Producto p) {
        return new ProductoDto(p.codigo, p.nombre, p.precio, p.stock, p.grupo,
                p.modalidad, p.descripcion, p.imagen, p.alt);
    }

    public Producto aEntidad() {
        Producto p = new Producto();
        p.codigo = codigo;
        p.nombre = nombre;
        p.precio = precio;
        p.stock = stock;
        p.grupo = grupo;
        p.modalidad = modalidad;
        p.descripcion = descripcion;
        p.imagen = imagen;
        p.alt = alt;
        return p;
    }
}

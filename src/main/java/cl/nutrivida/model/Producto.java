package cl.nutrivida.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Locale;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @NotBlank
    @Pattern(regexp = "[A-Za-z0-9_-]{3,30}")
    public String codigo;

    @NotBlank
    @Size(max = 100)
    public String nombre;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 10, fraction = 2)
    public BigDecimal precio;

    @NotNull
    @PositiveOrZero
    public Integer stock;

    @NotBlank
    @Pattern(regexp = "consultas|planes|evaluaciones|talleres")
    public String grupo;

    @Size(max = 250)
    public String modalidad;

    @Column(length = 1500)
    @Size(max = 1500)
    public String descripcion;

    @Size(max = 200)
    public String imagen;

    @Size(max = 250)
    public String alt;

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void normalizar() {
        codigo = codigo.toUpperCase(Locale.ROOT);
        nombre = nombre.trim();

        if (imagen == null || imagen.isBlank()) {
            imagen = "/imagenes/metabolica.jpg";
        }
        if (alt == null || alt.isBlank()) {
            alt = nombre;
        }
    }
}

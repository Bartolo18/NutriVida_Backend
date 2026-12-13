package cl.nutrivida.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "solicitudes")
public class Solicitud {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_codigo", foreignKey = @ForeignKey(
            foreignKeyDefinition = "foreign key (producto_codigo) references productos(codigo) on delete set null"))
    public Producto producto;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    public Usuario usuario;
    // Las solicitudes de la entrega anterior no descontaban cupos.
    public Boolean cupoReservado;
    public String servicio;
    public String nombre;
    public String correo;
    public LocalDate fecha;
    public String jornada;
    public String estado = "Pendiente";

    public boolean tieneReserva() { return Boolean.TRUE.equals(cupoReservado); }
}

package cl.nutrivida.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios") // "user" es palabra reservada en varias bases de datos
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password; // hash BCrypt

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    private String nombre;
    private String apellidos;
    private String revision = java.util.UUID.randomUUID().toString();
    // Las cuentas de la versión anterior tienen null hasta su primera edición.
    private Boolean activo = true;

    public boolean isActivo() { return !Boolean.FALSE.equals(activo); }
    public void desactivar() { activo = false; }
    public String getRevision() { return revision; }
    public void cambiarRevision() { revision = java.util.UUID.randomUUID().toString(); }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public Usuario() {
    }

    public Usuario(String username, String password, Rol rol) {
        this.username = username;
        this.password = password;
        this.rol = rol;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
}

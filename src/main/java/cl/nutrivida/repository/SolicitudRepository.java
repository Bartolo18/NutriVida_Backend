package cl.nutrivida.repository;

import cl.nutrivida.model.Solicitud;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {
    List<Solicitud> findAllByUsuario_UsernameOrderByIdDesc(String username);
    Optional<Solicitud> findByIdAndUsuario_Username(Long id, String username);
    boolean existsByProducto_CodigoAndCupoReservadoTrue(String codigo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Solicitud s where s.id = :id")
    Optional<Solicitud> buscarConBloqueo(@Param("id") Long id);
}

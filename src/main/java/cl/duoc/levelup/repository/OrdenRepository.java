package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Orden;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdenRepository extends JpaRepository<Orden, Long> {
    Optional<Orden> findByNumero(String numero);
    List<Orden> findAllByOrderByFechaDesc();
    List<Orden> findByClienteCorreoIgnoreCaseOrderByFechaDesc(String correo);
    long countByNumeroStartingWith(String prefijo);
}

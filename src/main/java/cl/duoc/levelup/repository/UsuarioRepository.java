package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    Optional<Usuario> findByRun(String run);
    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByRun(String run);
}

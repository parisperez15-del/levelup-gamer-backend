package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, String> {

    List<Producto> findByCategoriaNombreIgnoreCase(String categoria);

    long countByCategoriaId(Long categoriaId);

    @Query("SELECT p FROM Producto p WHERE p.precioOferta IS NOT NULL AND p.precioOferta < p.precio")
    List<Producto> buscarEnOferta();

    @Query("SELECT p FROM Producto p WHERE p.stockCritico > 0 AND p.stock <= p.stockCritico")
    List<Producto> buscarCriticos();
}

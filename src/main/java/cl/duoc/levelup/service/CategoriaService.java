package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.ProductoDtos.CategoriaResponse;
import cl.duoc.levelup.exception.ApiException;
import cl.duoc.levelup.model.Categoria;
import cl.duoc.levelup.repository.CategoriaRepository;
import cl.duoc.levelup.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repo;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository repo, ProductoRepository productos) {
        this.repo = repo;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return repo.findAll().stream()
                .sorted(Comparator.comparing(Categoria::getId))
                .map(c -> CategoriaResponse.desde(c, productos.countByCategoriaId(c.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorNombre(String nombre) {
        return repo.findByNombreIgnoreCase(nombre == null ? "" : nombre.trim())
                .orElseThrow(() -> ApiException.invalido("La categoría '" + nombre + "' no existe"));
    }

    @Transactional
    public CategoriaResponse crear(String nombre) {
        String limpio = nombre.trim();
        if (repo.existsByNombreIgnoreCase(limpio)) throw ApiException.conflicto("La categoría ya existe");
        return CategoriaResponse.desde(repo.save(new Categoria(limpio)), 0);
    }

    @Transactional
    public CategoriaResponse renombrar(Long id, String nombre) {
        Categoria c = repo.findById(id).orElseThrow(() -> ApiException.noEncontrado("Categoría no encontrada"));
        String limpio = nombre.trim();
        repo.findByNombreIgnoreCase(limpio)
                .filter(otra -> !otra.getId().equals(id))
                .ifPresent(otra -> { throw ApiException.conflicto("Ya existe otra categoría con ese nombre"); });
        c.setNombre(limpio);
        return CategoriaResponse.desde(repo.save(c), productos.countByCategoriaId(id));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria c = repo.findById(id).orElseThrow(() -> ApiException.noEncontrado("Categoría no encontrada"));
        long cantidad = productos.countByCategoriaId(id);
        if (cantidad > 0)
            throw ApiException.conflicto("No se puede eliminar: la categoría tiene " + cantidad + " producto(s)");
        repo.delete(c);
    }
}

package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.ProductoDtos.ProductoRequest;
import cl.duoc.levelup.dto.ProductoDtos.ProductoResponse;
import cl.duoc.levelup.exception.ApiException;
import cl.duoc.levelup.model.Producto;
import cl.duoc.levelup.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository repo;
    private final CategoriaService categorias;

    public ProductoService(ProductoRepository repo, CategoriaService categorias) {
        this.repo = repo;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String categoria) {
        List<Producto> lista = (categoria == null || categoria.isBlank())
                ? repo.findAll()
                : repo.findByCategoriaNombreIgnoreCase(categoria);
        return lista.stream().sorted(Comparator.comparing(Producto::getCodigo)).map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(String codigo) {
        return ProductoResponse.desde(buscar(codigo));
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> ofertas() {
        return repo.buscarEnOferta().stream().map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> criticos() {
        return repo.buscarCriticos().stream().map(ProductoResponse::desde).toList();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        String codigo = req.codigo().trim().toUpperCase();
        if (repo.existsById(codigo)) throw ApiException.conflicto("Ya existe un producto con ese código");
        Producto p = new Producto();
        p.setCodigo(codigo);
        copiar(req, p);
        return ProductoResponse.desde(repo.save(p));
    }

    @Transactional
    public ProductoResponse actualizar(String codigo, ProductoRequest req) {
        Producto p = buscar(codigo);
        copiar(req, p);
        return ProductoResponse.desde(repo.save(p));
    }

    @Transactional
    public void eliminar(String codigo) {
        repo.delete(buscar(codigo));
    }

    Producto buscar(String codigo) {
        return repo.findById(codigo.toUpperCase())
                .orElseThrow(() -> ApiException.noEncontrado("Producto " + codigo + " no encontrado"));
    }

    private void copiar(ProductoRequest req, Producto p) {
        if (req.precioOferta() != null && req.precioOferta() >= req.precio())
            throw ApiException.invalido("El precio de oferta debe ser menor al precio");
        p.setNombre(req.nombre().trim());
        p.setDescripcion(req.descripcion());
        p.setPrecio(req.precio());
        p.setPrecioOferta(req.precioOferta());
        p.setStock(req.stock());
        p.setStockCritico(req.stockCritico() == null ? 0 : req.stockCritico());
        p.setImagen(req.imagen() == null || req.imagen().isBlank() ? null : req.imagen().trim());
        p.setCategoria(categorias.buscarPorNombre(req.categoria()));
    }
}

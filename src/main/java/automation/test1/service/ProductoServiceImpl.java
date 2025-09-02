package automation.test1.service;

import automation.test1.entity.Producto;
import automation.test1.exception.ProductoNotFoundException;
import automation.test1.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductoServiceImpl implements ProductoService {


    @Autowired
    private ProductoRepository productoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Producto> obtenerTodosLosProductos() {
        return productoRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> obtenerProductoPorId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser un número positivo");
        }
        return productoRepository.findById(id);
    }

    @Override
    public Producto guardarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }

        // Verificar si ya existe un producto con el mismo nombre
        Optional<Producto> existente = productoRepository.findByNombre(producto.getNombre());
        if (existente.isPresent() && !existente.get().getId().equals(producto.getId())) {
            throw new IllegalStateException("Ya existe un producto con el nombre: " + producto.getNombre());
        }

        return productoRepository.save(producto);
    }

    @Override
    public Producto actualizarProducto(Long id, Producto producto) {
        Producto productoExistente = productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException(id));

        productoExistente.setNombre(producto.getNombre());
        productoExistente.setPrecio(producto.getPrecio());
        productoExistente.setStock(producto.getStock());

        return productoRepository.save(productoExistente);
    }

    @Override
    public Producto actualizarProductoParcial(Long id, Producto producto) {
        Producto productoExistente = productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException(id));

        // Solo actualizar campos que no sean nulos
        if (producto.getNombre() != null && !producto.getNombre().trim().isEmpty()) {
            productoExistente.setNombre(producto.getNombre());
        }

        if (producto.getPrecio() != null && producto.getPrecio() > 0) {
            productoExistente.setPrecio(producto.getPrecio());
        }

        if (producto.getStock() != null && producto.getStock() >= 0) {
            productoExistente.setStock(producto.getStock());
        }

        return productoRepository.save(productoExistente);
    }

    @Override
    public Producto actualizarStock(Long id, Integer nuevoStock) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException(id));

        if (nuevoStock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }

        producto.setStock(nuevoStock);
        return productoRepository.save(producto);
    }

    @Override
    public Producto actualizarPrecio(Long id, Double nuevoPrecio) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException(id));

        if (nuevoPrecio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero");
        }

        producto.setPrecio(nuevoPrecio);
        return productoRepository.save(producto);
    }

    @Override
    public void eliminarProducto(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ProductoNotFoundException(id);
        }
        productoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> obtenerProductosDisponibles() {
        return productoRepository.findProductosDisponibles();
    }


}

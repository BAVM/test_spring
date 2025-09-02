package automation.test1.service;

import automation.test1.entity.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoService {

    List<Producto> obtenerTodosLosProductos();
    Optional<Producto> obtenerProductoPorId(Long id);
    Producto guardarProducto(Producto producto);
    Producto actualizarProducto(Long id, Producto producto);
    Producto actualizarProductoParcial(Long id, Producto producto);
    Producto actualizarStock(Long id, Integer nuevoStock);
    Producto actualizarPrecio(Long id, Double nuevoPrecio);
    void eliminarProducto(Long id);
    List<Producto> buscarPorNombre(String nombre);
    List<Producto> obtenerProductosDisponibles();


}

package automation.test1.service;

import automation.test1.entity.Producto;
import automation.test1.exception.ProductoNotFoundException;
import automation.test1.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@DisplayName("Pruebas de Integración - ProductoService")
public class ProductoServiceTest {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ProductoRepository productoRepository;

    private Producto productoTest;

    @BeforeEach
    void setUp() {
        productoRepository.deleteAll();
        productoTest = new Producto("Producto Service Test", 199.99, 15);
    }

    @Test
    @DisplayName("Debe obtener todos los productos")
    void debeObtenerTodosLosProductos() {
        // Test obtener todos los productos
        productoRepository.save(productoTest);
        productoRepository.save(new Producto("Otro Producto", 299.99, 8));

        List<Producto> productos = productoService.obtenerTodosLosProductos();

        assertThat(productos).hasSize(2);
        assertThat(productos).extracting(Producto::getNombre)
                .contains("Producto Service Test", "Otro Producto");
    }

    @Test
    @DisplayName("Debe obtener un producto por ID")
    void debeObtenerProductoPorId() {
        // Test obterner producto por id
        Producto productoGuardado = productoRepository.save(productoTest);

        Optional<Producto> resultado = productoService.obtenerProductoPorId(productoGuardado.getId());

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNombre()).isEqualTo("Producto Service Test");
        assertThat(resultado.get().getPrecio()).isEqualTo(199.99);
    }

    @Test
    @DisplayName("Debe guardar un nuevo producto")
    void debeGuardarNuevoProducto() {
        // Test guardar producto
        Producto nuevoProducto = new Producto("Nuevo Producto", 399.99, 20);

        Producto productoGuardado = productoService.guardarProducto(nuevoProducto);

        assertThat(productoGuardado).isNotNull();
        assertThat(productoGuardado.getId()).isNotNull();
        assertThat(productoGuardado.getNombre()).isEqualTo("Nuevo Producto");

        // Verificar que se guardó en la base de datos
        Optional<Producto> verificacion = productoRepository.findById(productoGuardado.getId());
        assertThat(verificacion).isPresent();
    }

    @Test
    @DisplayName("Debe actualizar un producto existente")
    void debeActualizarProductoExistente() {
        // test actualizar producto
        Producto productoGuardado = productoRepository.save(productoTest);
        Producto datosActualizados = new Producto("Nombre Actualizado", 299.99, 25);

        Producto productoActualizado = productoService.actualizarProducto(
                productoGuardado.getId(), datosActualizados);

        assertThat(productoActualizado.getId()).isEqualTo(productoGuardado.getId());
        assertThat(productoActualizado.getNombre()).isEqualTo("Nombre Actualizado");
        assertThat(productoActualizado.getPrecio()).isEqualTo(299.99);
        assertThat(productoActualizado.getStock()).isEqualTo(25);
    }

    @Test
    @DisplayName("Debe eliminar un producto existente")
    void debeEliminarProductoExistente() {
        // Test eliminar producto
        Producto productoGuardado = productoRepository.save(productoTest);
        Long productoId = productoGuardado.getId();

        productoService.eliminarProducto(productoId);

        Optional<Producto> productoEliminado = productoRepository.findById(productoId);
        assertThat(productoEliminado).isEmpty();
    }

    @Test
    @DisplayName("Debe lanzar excepción al buscar producto inexistente")
    void debeLanzarExcepcionAlBuscarProductoInexistente() {
        // Test excepción producto
        Long idInexistente = 999L;

        assertThrows(ProductoNotFoundException.class, () -> {
            productoService.eliminarProducto(idInexistente);
        });
    }

    @Test
    @DisplayName("Debe manejar argumentos inválidos")
    void debeManejarArgumentosInvalidos() {
        // Test argumentos validos
        assertThrows(IllegalArgumentException.class, () -> {
            productoService.obtenerProductoPorId(null);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            productoService.obtenerProductoPorId(-1L);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            productoService.guardarProducto(null);
        });
    }

    @Test
    @DisplayName("Debe actualizar producto parcialmente")
    void debeActualizarProductoParcialmente() {
        // Test actualziar producto parcial
        Producto productoGuardado = productoRepository.save(productoTest);
        Producto datosParciales = new Producto();
        datosParciales.setPrecio(299.99); // Solo actualizar precio

        Producto productoActualizado = productoService.actualizarProductoParcial(
                productoGuardado.getId(), datosParciales);

        assertThat(productoActualizado.getId()).isEqualTo(productoGuardado.getId());
        assertThat(productoActualizado.getNombre()).isEqualTo("Producto Service Test"); // Sin cambios
        assertThat(productoActualizado.getPrecio()).isEqualTo(299.99); // Actualizado
        assertThat(productoActualizado.getStock()).isEqualTo(15); // Sin cambios
    }

    @Test
    @DisplayName("Debe actualizar solo el stock")
    void debeActualizarSoloStock() {
        // Test actulizar solo stock
        Producto productoGuardado = productoRepository.save(productoTest);
        Integer nuevoStock = 50;

        Producto productoActualizado = productoService.actualizarStock(
                productoGuardado.getId(), nuevoStock);

        assertThat(productoActualizado.getStock()).isEqualTo(50);
        assertThat(productoActualizado.getNombre()).isEqualTo("Producto Service Test"); // Sin cambios
        assertThat(productoActualizado.getPrecio()).isEqualTo(199.99); // Sin cambios
    }

    @Test
    @DisplayName("Debe actualizar solo el precio")
    void debeActualizarSoloPrecio() {
        // Test actualizar solo precio
        Producto productoGuardado = productoRepository.save(productoTest);
        Double nuevoPrecio = 399.99;

        Producto productoActualizado = productoService.actualizarPrecio(
                productoGuardado.getId(), nuevoPrecio);

        assertThat(productoActualizado.getPrecio()).isEqualTo(399.99);
        assertThat(productoActualizado.getNombre()).isEqualTo("Producto Service Test"); // Sin cambios
        assertThat(productoActualizado.getStock()).isEqualTo(15); // Sin cambios
    }

    @Test
    @DisplayName("Debe lanzar excepción al actualizar stock con valor negativo")
    void debeLanzarExcepcionStockNegativo() {
        // Test excepción
        Producto productoGuardado = productoRepository.save(productoTest);

        assertThrows(IllegalArgumentException.class, () -> {
            productoService.actualizarStock(productoGuardado.getId(), -5);
        });
    }

    @Test
    @DisplayName("Debe lanzar excepción al actualizar precio con valor inválido")
    void debeLanzarExcepcionPrecioInvalido() {
        // Test excepción
        Producto productoGuardado = productoRepository.save(productoTest);

        assertThrows(IllegalArgumentException.class, () -> {
            productoService.actualizarPrecio(productoGuardado.getId(), -50.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            productoService.actualizarPrecio(productoGuardado.getId(), 0.0);
        });
    }

    @Test
    @DisplayName("Debe lanzar excepción al actualizar producto inexistente")
    void debeLanzarExcepcionActualizarProductoInexistente() {
        // Test excepción
        Long idInexistente = 999L;

        assertThrows(ProductoNotFoundException.class, () -> {
            productoService.actualizarProductoParcial(idInexistente, new Producto());
        });

        assertThrows(ProductoNotFoundException.class, () -> {
            productoService.actualizarStock(idInexistente, 10);
        });

        assertThrows(ProductoNotFoundException.class, () -> {
            productoService.actualizarPrecio(idInexistente, 100.0);
        });
    }

}

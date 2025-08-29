package automation.test1.repository;

import automation.test1.entity.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@DisplayName("Pruebas de Integración - ProductoRepository")
public class ProductoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductoRepository productoRepository;

    private Producto productoTest;

    @BeforeEach
    void setUp() {
        productoTest = new Producto("Producto Test", 99.99, 10);
    }

    @Test
    @DisplayName("Debe guardar un producto correctamente")
    void debeGuardarProducto() {
        // test para guardar productos
        Producto producto = new Producto("Smartphone", 599.99, 5);


        Producto productoGuardado = productoRepository.save(producto);


        assertThat(productoGuardado).isNotNull();
        assertThat(productoGuardado.getId()).isNotNull();
        assertThat(productoGuardado.getNombre()).isEqualTo("Smartphone");
        assertThat(productoGuardado.getPrecio()).isEqualTo(599.99);
        assertThat(productoGuardado.getStock()).isEqualTo(5);
    }

    @Test
    @DisplayName("Debe encontrar un producto por ID")
    void debeEncontrarProductoPorId() {
        // test para encontrar productos por id
        Producto producto = entityManager.persistFlushFind(productoTest);


        Optional<Producto> productoEncontrado = productoRepository.findById(producto.getId());


        assertThat(productoEncontrado).isPresent();
        assertThat(productoEncontrado.get().getNombre()).isEqualTo("Producto Test");
        assertThat(productoEncontrado.get().getPrecio()).isEqualTo(99.99);
        assertThat(productoEncontrado.get().getStock()).isEqualTo(10);
    }

    @Test
    @DisplayName("Debe eliminar un producto correctamente")
    void debeEliminarProducto() {
        // test para eliminar producto
        Producto producto = entityManager.persistFlushFind(productoTest);
        Long productoId = producto.getId();


        productoRepository.deleteById(productoId);
        entityManager.flush();


        Optional<Producto> productoEliminado = productoRepository.findById(productoId);
        assertThat(productoEliminado).isEmpty();
    }

    @Test
    @DisplayName("Debe encontrar productos por nombre (ignorando mayúsculas)")
    void debeEncontrarProductosPorNombre() {
        // test para encontrar productos por nombre
        entityManager.persist(new Producto("Laptop Gaming", 1499.99, 3));
        entityManager.persist(new Producto("Laptop Oficina", 899.99, 7));
        entityManager.flush();


        List<Producto> productos = productoRepository.findByNombreContainingIgnoreCase("laptop");


        assertThat(productos).hasSize(2);
        assertThat(productos).extracting(Producto::getNombre)
                .containsExactlyInAnyOrder("Laptop Gaming", "Laptop Oficina");
    }

    @Test
    @DisplayName("Debe encontrar productos disponibles (stock > 0)")
    void debeEncontrarProductosDisponibles() {
        // test para encontrar productos por stock
        entityManager.persist(new Producto("Producto Disponible", 50.0, 5));
        entityManager.persist(new Producto("Producto Agotado", 75.0, 0));
        entityManager.flush();


        List<Producto> disponibles = productoRepository.findProductosDisponibles();

        
        assertThat(disponibles).allMatch(p -> p.getStock() > 0);
        assertThat(disponibles).extracting(Producto::getNombre)
                .doesNotContain("Producto Agotado");
    }


}

package automation.test1.controller;

import automation.test1.entity.Producto;
import automation.test1.repository.ProductoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Pruebas de Integración - ProductoController")
public class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        productoRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /productos - Debe devolver lista completa de productos")
    void debeRetornarListaCompletaProductos() throws Exception {
        // Test lista productos
        productoRepository.save(new Producto("Producto 1", 100.0, 10));
        productoRepository.save(new Producto("Producto 2", 200.0, 20));

        mockMvc.perform(get("/productos"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre", is("Producto 1")))
                .andExpect(jsonPath("$[0].precio", is(100.0)))
                .andExpect(jsonPath("$[1].nombre", is("Producto 2")))
                .andExpect(jsonPath("$[1].precio", is(200.0)));
    }

    @Test
    @DisplayName("POST /productos - Debe crear un nuevo producto y retornar 201")
    void debeCrearNuevoProducto() throws Exception {
        // Test crear nuevos prodcutos
        Producto nuevoProducto = new Producto("Tablet Samsung", 399.99, 15);
        String productoJson = objectMapper.writeValueAsString(nuevoProducto);

        mockMvc.perform(post("/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre", is("Tablet Samsung")))
                .andExpect(jsonPath("$.precio", is(399.99)))
                .andExpect(jsonPath("$.stock", is(15)))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @DisplayName("GET /productos/{id} - Debe retornar producto por ID")
    void debeRetornarProductoPorId() throws Exception {
        // Tesr retornar producto id
        Producto producto = productoRepository.save(new Producto("iPhone 13", 999.99, 8));

        mockMvc.perform(get("/productos/{id}", producto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(producto.getId().intValue())))
                .andExpect(jsonPath("$.nombre", is("iPhone 13")))
                .andExpect(jsonPath("$.precio", is(999.99)))
                .andExpect(jsonPath("$.stock", is(8)));
    }

    @Test
    @DisplayName("GET /productos/{id} - Debe retornar 404 si producto no existe")
    void debeRetornar404SiProductoNoExiste() throws Exception {
        // Test retornar 404
        Long idInexistente = 999L;

        mockMvc.perform(get("/productos/{id}", idInexistente))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /productos/{id} - Debe eliminar producto y retornar 204")
    void debeEliminarProducto() throws Exception {
        // Test eliminar producto
        Producto producto = productoRepository.save(new Producto("Producto a Eliminar", 150.0, 5));

        mockMvc.perform(delete("/productos/{id}", producto.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/productos/{id}", producto.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /productos/{id} - Debe retornar 404 si producto no existe")
    void debeRetornar404AlEliminarProductoInexistente() throws Exception {
        // Test retornar 404
        Long idInexistente = 999L;

        mockMvc.perform(delete("/productos/{id}", idInexistente))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /productos/{id} - Debe actualizar producto completamente")
    void debeActualizarProductoCompleto() throws Exception {
        // Test actualziar prodcuto
        Producto producto = productoRepository.save(new Producto("Producto Original", 100.0, 10));
        Producto datosActualizados = new Producto("Producto Actualizado", 150.0, 20);
        String productoJson = objectMapper.writeValueAsString(datosActualizados);

        mockMvc.perform(put("/productos/{id}", producto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Producto Actualizado")))
                .andExpect(jsonPath("$.precio", is(150.0)))
                .andExpect(jsonPath("$.stock", is(20)));
    }

    @Test
    @DisplayName("PUT /productos/{id} - Debe retornar 404 si producto no existe")
    void debePutRetornar404SiProductoNoExiste() throws Exception {
        // Tset retornar 404
        Long idInexistente = 999L;
        Producto datosActualizados = new Producto("Producto Nuevo", 150.0, 20);
        String productoJson = objectMapper.writeValueAsString(datosActualizados);

        mockMvc.perform(put("/productos/{id}", idInexistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PATCH /productos/{id} - Debe actualizar producto parcialmente")
    void debeActualizarProductoParcial() throws Exception {
        // Test actualizar producto
        Producto producto = productoRepository.save(new Producto("Producto Original", 100.0, 10));

        // Solo actualizar precio y stock, mantener nombre
        String updateJson = "{\"precio\": 200.0, \"stock\": 25}";

        mockMvc.perform(patch("/productos/{id}", producto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Producto Original"))) // Nombre sin cambios
                .andExpect(jsonPath("$.precio", is(200.0))) // Precio actualizado
                .andExpect(jsonPath("$.stock", is(25))); // Stock actualizado
    }

    @Test
    @DisplayName("PATCH /productos/{id} - Debe actualizar solo nombre")
    void debeActualizarSoloNombre() throws Exception {
        // Test actualizar nombre
        Producto producto = productoRepository.save(new Producto("Producto Original", 100.0, 10));

        String updateJson = "{\"nombre\": \"Nuevo Nombre\"}";

        mockMvc.perform(patch("/productos/{id}", producto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Nuevo Nombre")))
                .andExpect(jsonPath("$.precio", is(100.0))) // Sin cambios
                .andExpect(jsonPath("$.stock", is(10))); // Sin cambios
    }

    @Test
    @DisplayName("PATCH /productos/{id}/stock - Debe actualizar solo el stock")
    void debeActualizarSoloStock() throws Exception {
        // Test actualizar stock
        Producto producto = productoRepository.save(new Producto("Producto Test", 100.0, 10));

        String stockJson = "{\"stock\": 50}";

        mockMvc.perform(patch("/productos/{id}/stock", producto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(stockJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Producto Test"))) // Sin cambios
                .andExpect(jsonPath("$.precio", is(100.0))) // Sin cambios
                .andExpect(jsonPath("$.stock", is(50))); // Actualizado
    }

    @Test
    @DisplayName("PATCH /productos/{id}/precio - Debe actualizar solo el precio")
    void debeActualizarSoloPrecio() throws Exception {
        // Test actualizar precio
        Producto producto = productoRepository.save(new Producto("Producto Test", 100.0, 10));

        String precioJson = "{\"precio\": 299.99}";

        mockMvc.perform(patch("/productos/{id}/precio", producto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(precioJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Producto Test"))) // Sin cambios
                .andExpect(jsonPath("$.precio", is(299.99))) // Actualizado
                .andExpect(jsonPath("$.stock", is(10))); // Sin cambios
    }

    @Test
    @DisplayName("PATCH /productos/{id}/stock - Debe retornar 400 para stock negativo")
    void debeRetornar400ParaStockNegativo() throws Exception {
        // Test retornar 400
        Producto producto = productoRepository.save(new Producto("Producto Test", 100.0, 10));

        String stockJson = "{\"stock\": -5}";

        mockMvc.perform(patch("/productos/{id}/stock", producto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(stockJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH /productos/{id}/precio - Debe retornar 400 para precio inválido")
    void debeRetornar400ParaPrecioInvalido() throws Exception {
        // Test retornar 400
        Producto producto = productoRepository.save(new Producto("Producto Test", 100.0, 10));

        String precioJson = "{\"precio\": -50.0}";

        mockMvc.perform(patch("/productos/{id}/precio", producto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(precioJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH /productos/{id} - Debe ignorar campos nulos o vacíos")
    void debeIgnorarCamposNulosOVacios() throws Exception {
        // Test campos nulos
        Producto producto = productoRepository.save(new Producto("Producto Original", 100.0, 10));

        // JSON con campos nulos y vacíos
        String updateJson = "{\"nombre\": \"\", \"precio\": null, \"stock\": 0}";

        mockMvc.perform(patch("/productos/{id}", producto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Producto Original"))) // Nombre sin cambios (vacío ignorado)
                .andExpect(jsonPath("$.precio", is(100.0))) // Precio sin cambios (null ignorado)
                .andExpect(jsonPath("$.stock", is(0))); // Stock actualizado a 0 (válido)
    }

    @Test
    @DisplayName("PATCH endpoints - Deben retornar 404 para productos inexistentes")
    void debePatchRetornar404ParaProductosInexistentes() throws Exception {
        // Test retornar 404
        Long idInexistente = 999L;

        mockMvc.perform(patch("/productos/{id}", idInexistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"Test\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/productos/{id}/stock", idInexistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stock\": 10}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/productos/{id}/precio", idInexistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"precio\": 100.0}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /productos - Debe retornar 400 para datos inválidos")
    void debeRetornar400ParaDatosInvalidos() throws Exception {
        // Test retornar 400
        Producto productoInvalido = new Producto("", -10.0, -5);
        String productoJson = objectMapper.writeValueAsString(productoInvalido);

        mockMvc.perform(post("/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /productos/buscar - Debe buscar productos por nombre")
    void debeBuscarProductosPorNombre() throws Exception {
        // Test buscar producto por nombre
        productoRepository.save(new Producto("Laptop Dell", 1200.0, 5));
        productoRepository.save(new Producto("Laptop HP", 1000.0, 3));
        productoRepository.save(new Producto("Mouse Logitech", 50.0, 10));

        mockMvc.perform(get("/productos/buscar")
                        .param("nombre", "laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre").value(org.hamcrest.Matchers.containsString("Laptop")))
                .andExpect(jsonPath("$[1].nombre").value(org.hamcrest.Matchers.containsString("Laptop")));
    }

    @Test
    @DisplayName("GET /productos/disponibles - Debe retornar solo productos con stock")
    void debeRetornarSoloProductosDisponibles() throws Exception {
        // Test de retorno productos
        productoRepository.save(new Producto("Producto Disponible", 100.0, 5));
        productoRepository.save(new Producto("Producto Agotado", 200.0, 0));

        mockMvc.perform(get("/productos/disponibles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre", is("Producto Disponible")));
    }

}

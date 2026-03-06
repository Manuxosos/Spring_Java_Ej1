package com.ejemplo.biblioteca;

import com.ejemplo.biblioteca.service.LibroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          TESTS DE SPRING BOOT                               ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * @SpringBootTest → Arranca el contexto completo de Spring para los tests.
 *   Esto es un "Integration Test": prueba que todos los componentes
 *   funcionan juntos correctamente.
 *
 * Para tests unitarios (más rápidos), se usa Mockito:
 *   @ExtendWith(MockitoExtension.class)
 *   @Mock LibroRepository libroRepository;
 *   @InjectMocks LibroService libroService;
 *
 * Tipos de tests en Spring:
 *
 * 1. Unit Test (@ExtendWith(MockitoExtension))
 *    → Solo prueba una clase aislada, mockea sus dependencias
 *    → Muy rápido (no levanta contexto Spring)
 *
 * 2. Slice Test (@WebMvcTest, @DataJpaTest)
 *    → Solo carga una capa de la aplicación
 *    → @WebMvcTest: solo controladores (sin BD)
 *    → @DataJpaTest: solo repositorios (con BD H2)
 *
 * 3. Integration Test (@SpringBootTest)
 *    → Levanta el contexto completo
 *    → Más lento pero más realista
 *
 * AssertJ (assertThat) → librería fluida para aserciones:
 *   assertThat(valor).isNotNull()
 *   assertThat(lista).hasSize(5)
 *   assertThat(string).contains("texto")
 */
@SpringBootTest
class BibliotecaApplicationTests {

    @Autowired
    private LibroService libroService;

    /**
     * Prueba básica: el contexto de Spring levanta correctamente.
     * Si falla → hay un error de configuración en la app.
     */
    @Test
    void contextLoads() {
        // Si el contexto no levanta, el test falla automáticamente.
        // Este test es la primera barrera de calidad.
        assertThat(libroService).isNotNull();
    }

    /**
     * Prueba que los datos iniciales se cargaron.
     */
    @Test
    void hayLibrosEnLaBase() {
        var libros = libroService.obtenerTodos(0, 100, "titulo");
        assertThat(libros.getTotalElements()).isGreaterThan(0);
        System.out.println("📚 Libros en BD: " + libros.getTotalElements());
    }

    /**
     * Prueba la búsqueda de libros.
     */
    @Test
    void busquedaDeLibrosFunciona() {
        var resultado = libroService.buscarGeneral("clean", 0, 10);
        assertThat(resultado.getContent()).isNotEmpty();
        System.out.println("🔍 Libros encontrados con 'clean': " + resultado.getTotalElements());
    }

}

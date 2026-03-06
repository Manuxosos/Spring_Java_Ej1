package com.ejemplo.biblioteca.config;

import com.ejemplo.biblioteca.entity.*;
import com.ejemplo.biblioteca.entity.enums.EstadoPrestamo;
import com.ejemplo.biblioteca.entity.enums.Rol;
import com.ejemplo.biblioteca.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          INICIALIZADOR DE DATOS DE EJEMPLO                  ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Carga datos de ejemplo al arrancar la aplicación.
 * Muy útil durante el desarrollo y para demos.
 *
 * @Bean CommandLineRunner → Spring Boot ejecuta este método
 *   automáticamente justo después de arrancar.
 *   Es equivalente a @PostConstruct en beans, pero con acceso
 *   al contexto completo de Spring.
 *
 * Alternativas para cargar datos iniciales:
 * 1. CommandLineRunner (este ejemplo)
 * 2. ApplicationRunner → similar pero con ApplicationArguments
 * 3. data.sql / import.sql → scripts SQL ejecutados por Hibernate
 * 4. Liquibase / Flyway → herramientas de migración de BD
 *
 * En producción: usa Flyway o Liquibase para control de versiones de esquema.
 */
@Configuration
@Slf4j
@RequiredArgsConstructor
public class DataInitializer {

    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner inicializarDatos(
            UsuarioRepository usuarioRepository,
            AutorRepository autorRepository,
            CategoriaRepository categoriaRepository,
            LibroRepository libroRepository,
            PrestamoRepository prestamoRepository) {

        return args -> {
            log.info("═══════════════════════════════════════════════");
            log.info("  Inicializando datos de ejemplo...");
            log.info("═══════════════════════════════════════════════");

            // ──────────────────────────────────────────────────────
            // USUARIOS
            // ──────────────────────────────────────────────────────

            Usuario admin = usuarioRepository.save(Usuario.builder()
                    .nombre("Admin")
                    .apellido("Sistema")
                    .email("admin@biblioteca.com")
                    .password(passwordEncoder.encode("Admin1234"))
                    .rol(Rol.ROLE_ADMIN)
                    .activo(true)
                    .build());

            Usuario juan = usuarioRepository.save(Usuario.builder()
                    .nombre("Juan")
                    .apellido("García")
                    .email("juan@email.com")
                    .password(passwordEncoder.encode("Usuario1234"))
                    .rol(Rol.ROLE_USUARIO)
                    .activo(true)
                    .build());

            Usuario maria = usuarioRepository.save(Usuario.builder()
                    .nombre("María")
                    .apellido("López")
                    .email("maria@email.com")
                    .password(passwordEncoder.encode("Usuario1234"))
                    .rol(Rol.ROLE_USUARIO)
                    .activo(true)
                    .build());

            log.info("  ✓ Usuarios creados: {}, {}, {}",
                    admin.getEmail(), juan.getEmail(), maria.getEmail());

            // ──────────────────────────────────────────────────────
            // CATEGORÍAS
            // ──────────────────────────────────────────────────────

            Categoria ficcion = categoriaRepository.save(Categoria.builder()
                    .nombre("Ficción")
                    .descripcion("Novelas y relatos de ficción literaria")
                    .build());

            Categoria programacion = categoriaRepository.save(Categoria.builder()
                    .nombre("Programación")
                    .descripcion("Libros sobre desarrollo de software y tecnología")
                    .build());

            Categoria ciencia = categoriaRepository.save(Categoria.builder()
                    .nombre("Ciencia")
                    .descripcion("Libros de divulgación científica")
                    .build());

            Categoria historia = categoriaRepository.save(Categoria.builder()
                    .nombre("Historia")
                    .descripcion("Historia universal, española y mundial")
                    .build());

            Categoria autoayuda = categoriaRepository.save(Categoria.builder()
                    .nombre("Autoayuda")
                    .descripcion("Desarrollo personal y profesional")
                    .build());

            log.info("  ✓ Categorías creadas: 5");

            // ──────────────────────────────────────────────────────
            // AUTORES
            // ──────────────────────────────────────────────────────

            Autor cervantes = autorRepository.save(Autor.builder()
                    .nombre("Miguel")
                    .apellido("de Cervantes")
                    .nacionalidad("Española")
                    .biografia("Miguel de Cervantes Saavedra (1547-1616), escritor español, " +
                               "considerado la máxima figura de la literatura española.")
                    .build());

            Autor martin = autorRepository.save(Autor.builder()
                    .nombre("Robert C.")
                    .apellido("Martin")
                    .nacionalidad("Estadounidense")
                    .biografia("Ingeniero de software conocido como 'Uncle Bob'. " +
                               "Autor de libros clave sobre buenas prácticas de desarrollo.")
                    .build());

            Autor hawking = autorRepository.save(Autor.builder()
                    .nombre("Stephen")
                    .apellido("Hawking")
                    .nacionalidad("Británica")
                    .biografia("Físico teórico y cosmólogo británico (1942-2018). " +
                               "Conocido por sus trabajos sobre agujeros negros y cosmología.")
                    .build());

            Autor fowler = autorRepository.save(Autor.builder()
                    .nombre("Martin")
                    .apellido("Fowler")
                    .nacionalidad("Británica")
                    .biografia("Consultor de software y autor. Especialista en diseño orientado " +
                               "a objetos, refactoring y arquitecturas empresariales.")
                    .build());

            Autor covey = autorRepository.save(Autor.builder()
                    .nombre("Stephen R.")
                    .apellido("Covey")
                    .nacionalidad("Estadounidense")
                    .biografia("Educador, autor y empresario estadounidense (1932-2012). " +
                               "Conocido por '7 Hábitos de la Gente Altamente Efectiva'.")
                    .build());

            Autor gabo = autorRepository.save(Autor.builder()
                    .nombre("Gabriel")
                    .apellido("García Márquez")
                    .nacionalidad("Colombiana")
                    .biografia("Novelista, cuentista y periodista colombiano (1927-2014). " +
                               "Premio Nobel de Literatura 1982. Máximo exponente del realismo mágico.")
                    .build());

            log.info("  ✓ Autores creados: 6");

            // ──────────────────────────────────────────────────────
            // LIBROS
            // ──────────────────────────────────────────────────────

            Libro donQuijote = libroRepository.save(Libro.builder()
                    .titulo("Don Quijote de la Mancha")
                    .isbn("9788420412146")
                    .anioPublicacion(1605)
                    .descripcion("La obra cumbre de la literatura española. Las aventuras del " +
                                 "ingenioso hidalgo Don Quijote de la Mancha y su fiel escudero Sancho Panza.")
                    .precio(new BigDecimal("24.99"))
                    .stockTotal(3)
                    .stockDisponible(3)
                    .autor(cervantes)
                    .categoria(ficcion)
                    .build());

            Libro cleanCode = libroRepository.save(Libro.builder()
                    .titulo("Clean Code: A Handbook of Agile Software Craftsmanship")
                    .isbn("9780132350884")
                    .anioPublicacion(2008)
                    .descripcion("Una guía fundamental para escribir código limpio, legible y mantenible. " +
                                 "Essential reading para cualquier desarrollador de software.")
                    .precio(new BigDecimal("45.00"))
                    .stockTotal(5)
                    .stockDisponible(5)
                    .autor(martin)
                    .categoria(programacion)
                    .build());

            Libro breviarioFisica = libroRepository.save(Libro.builder()
                    .titulo("Breve Historia del Tiempo")
                    .isbn("9788483067901")
                    .anioPublicacion(1988)
                    .descripcion("Una exploración accesible de los grandes enigmas de la física y el cosmos: " +
                                 "el Big Bang, los agujeros negros, la teoría del todo.")
                    .precio(new BigDecimal("15.95"))
                    .stockTotal(4)
                    .stockDisponible(4)
                    .autor(hawking)
                    .categoria(ciencia)
                    .build());

            Libro refactoring = libroRepository.save(Libro.builder()
                    .titulo("Refactoring: Improving the Design of Existing Code")
                    .isbn("9780201485677")
                    .anioPublicacion(1999)
                    .descripcion("El libro definitivo sobre cómo mejorar el diseño de código existente " +
                                 "sin cambiar su comportamiento externo.")
                    .precio(new BigDecimal("52.00"))
                    .stockTotal(3)
                    .stockDisponible(3)
                    .autor(fowler)
                    .categoria(programacion)
                    .build());

            Libro sieteHabitos = libroRepository.save(Libro.builder()
                    .titulo("Los 7 Hábitos de la Gente Altamente Efectiva")
                    .isbn("9788449324543")
                    .anioPublicacion(1989)
                    .descripcion("Un enfoque integral y reflexivo de la vida y las relaciones humanas " +
                                 "que va mucho más allá de las actitudes y comportamientos.")
                    .precio(new BigDecimal("19.90"))
                    .stockTotal(6)
                    .stockDisponible(6)
                    .autor(covey)
                    .categoria(autoayuda)
                    .build());

            Libro cienAnios = libroRepository.save(Libro.builder()
                    .titulo("Cien Años de Soledad")
                    .isbn("9788497592208")
                    .anioPublicacion(1967)
                    .descripcion("La obra maestra del realismo mágico. La saga de la familia Buendía " +
                                 "en el mítico pueblo de Macondo a lo largo de siete generaciones.")
                    .precio(new BigDecimal("22.50"))
                    .stockTotal(4)
                    .stockDisponible(3) // 1 prestado
                    .autor(gabo)
                    .categoria(ficcion)
                    .build());

            Libro cleanArchitecture = libroRepository.save(Libro.builder()
                    .titulo("Clean Architecture: A Craftsman's Guide to Software Structure and Design")
                    .isbn("9780134494166")
                    .anioPublicacion(2017)
                    .descripcion("Principios, patrones y prácticas para diseñar arquitecturas de software " +
                                 "robustas y mantenibles.")
                    .precio(new BigDecimal("49.99"))
                    .stockTotal(3)
                    .stockDisponible(3)
                    .autor(martin)
                    .categoria(programacion)
                    .build());

            log.info("  ✓ Libros creados: 7");

            // ──────────────────────────────────────────────────────
            // PRÉSTAMOS DE EJEMPLO
            // ──────────────────────────────────────────────────────

            // Juan tiene "Cien Años de Soledad" prestado
            prestamoRepository.save(Prestamo.builder()
                    .usuario(juan)
                    .libro(cienAnios)
                    .fechaLimiteDevolucion(LocalDate.now().plusDays(14))
                    .estado(EstadoPrestamo.ACTIVO)
                    .observaciones("Primera lectura del libro")
                    .build());

            // María devolvió Don Quijote (historial)
            Prestamo prestamoDevuelto = prestamoRepository.save(Prestamo.builder()
                    .usuario(maria)
                    .libro(donQuijote)
                    .fechaLimiteDevolucion(LocalDate.now().minusDays(7))
                    .estado(EstadoPrestamo.DEVUELTO)
                    .build());
            prestamoDevuelto.registrarDevolucion();
            prestamoRepository.save(prestamoDevuelto);

            log.info("  ✓ Préstamos de ejemplo creados: 2");

            log.info("═══════════════════════════════════════════════");
            log.info("  ✅ Datos inicializados correctamente");
            log.info("═══════════════════════════════════════════════");
            log.info("  🌐 API:       http://localhost:8080/api");
            log.info("  📚 Swagger:   http://localhost:8080/swagger-ui.html");
            log.info("  🗄️  H2:        http://localhost:8080/h2-console");
            log.info("  💚 Health:    http://localhost:8080/actuator/health");
            log.info("─────────────────────────────────────────────────");
            log.info("  👤 Admin:     admin@biblioteca.com / Admin1234");
            log.info("  👤 Usuario:   juan@email.com / Usuario1234");
            log.info("═══════════════════════════════════════════════");
        };
    }

}

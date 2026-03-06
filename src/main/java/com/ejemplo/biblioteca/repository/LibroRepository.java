package com.ejemplo.biblioteca.repository;

import com.ejemplo.biblioteca.entity.Libro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║           REPOSITORIO: LIBRO                                ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Demuestra características avanzadas de Spring Data JPA:
 * - Paginación y ordenación (Pageable)
 * - Proyecciones (seleccionar solo algunos campos)
 * - Consultas con JOIN
 * - Consultas con múltiples condiciones
 */
@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Busca por ISBN (identificador único del libro)
    Optional<Libro> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    // ──────────────────────────────────────────────────────
    // PAGINACIÓN - Muy importante en APIs reales
    // ──────────────────────────────────────────────────────

    /**
     * Devuelve libros paginados por categoría.
     *
     * Page<Libro> → contiene los resultados + metadatos de paginación:
     *   - total de elementos
     *   - total de páginas
     *   - página actual
     *   - ¿hay página siguiente/anterior?
     *
     * Pageable → define: página, tamaño, ordenación
     * Ejemplo: PageRequest.of(0, 10, Sort.by("titulo"))
     *   → página 0, 10 elementos, ordenado por título
     */
    Page<Libro> findByCategoriaId(Long categoriaId, Pageable pageable);

    Page<Libro> findByAutorId(Long autorId, Pageable pageable);

    // Libros disponibles para préstamo
    List<Libro> findByStockDisponibleGreaterThan(Integer stock);

    // Busca por título (parcial, sin importar mayúsculas)
    Page<Libro> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);

    // ──────────────────────────────────────────────────────
    // JPQL avanzado con JOIN FETCH
    // ──────────────────────────────────────────────────────

    /**
     * JOIN FETCH: carga el autor junto con el libro en una sola consulta.
     *
     * Sin JOIN FETCH: Hibernate hace N+1 consultas
     *   1 consulta para todos los libros +
     *   N consultas para el autor de cada libro
     *
     * Con JOIN FETCH: solo 1 consulta con JOIN
     *   SELECT * FROM libros l JOIN autores a ON l.autor_id = a.id
     *
     * El problema N+1 es uno de los más comunes en Spring/Hibernate.
     */
    @Query("SELECT l FROM Libro l JOIN FETCH l.autor WHERE l.id = :id")
    Optional<Libro> findByIdWithAutor(@Param("id") Long id);

    /**
     * Búsqueda de texto libre en varios campos.
     * Busca en título, descripción y nombre/apellido del autor.
     */
    @Query("SELECT l FROM Libro l JOIN l.autor a WHERE " +
           "LOWER(l.titulo) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(l.descripcion) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(a.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(a.apellido) LIKE LOWER(CONCAT('%', :texto, '%'))")
    Page<Libro> buscarPorTexto(@Param("texto") String texto, Pageable pageable);

    /**
     * Estadísticas: count de libros por categoría.
     * Devuelve una lista de Object[] con [nombreCategoria, cantidadLibros]
     *
     * En Spring Data también puedes usar Projections (interfaces/clases)
     * para que devuelva objetos tipados en vez de Object[].
     */
    @Query("SELECT c.nombre, COUNT(l) FROM Libro l JOIN l.categoria c GROUP BY c.nombre ORDER BY COUNT(l) DESC")
    List<Object[]> contarLibrosPorCategoria();

}

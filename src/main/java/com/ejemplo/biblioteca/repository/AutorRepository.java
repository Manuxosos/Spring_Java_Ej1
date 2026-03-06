package com.ejemplo.biblioteca.repository;

import com.ejemplo.biblioteca.entity.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          REPOSITORIO: Spring Data JPA                       ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * @Repository → Marca esta interfaz como componente de acceso a datos.
 *               Spring genera automáticamente la implementación.
 *
 * JpaRepository<Autor, Long>:
 *   - Autor → la entidad que maneja
 *   - Long  → el tipo del ID
 *
 * Al extender JpaRepository, obtenemos GRATIS:
 *
 *   save(entity)       → INSERT o UPDATE (según si tiene ID)
 *   findById(id)       → SELECT WHERE id = ?
 *   findAll()          → SELECT * FROM autores
 *   findAll(Pageable)  → SELECT con paginación
 *   count()            → COUNT(*)
 *   existsById(id)     → EXISTS
 *   deleteById(id)     → DELETE WHERE id = ?
 *   delete(entity)     → DELETE por objeto
 *   deleteAll()        → DELETE *
 *   saveAll(list)      → batch INSERT/UPDATE
 *   ... y muchos más
 *
 * Todo esto sin escribir una sola línea de SQL.
 *
 * ─────────────────────────────────────────────────────────
 *  QUERY METHODS (métodos que generan SQL por el nombre)
 * ─────────────────────────────────────────────────────────
 *
 *  Spring analiza el nombre del método y genera el SQL:
 *
 *  findByNombre(String nombre)
 *  → SELECT * FROM autores WHERE nombre = ?
 *
 *  findByNacionalidadContainingIgnoreCase(String texto)
 *  → SELECT * FROM autores WHERE LOWER(nacionalidad) LIKE %?%
 *
 *  findByNombreAndApellido(String nombre, String apellido)
 *  → SELECT * FROM autores WHERE nombre = ? AND apellido = ?
 *
 *  existsByNombreAndApellido(...)
 *  → SELECT EXISTS(SELECT 1 FROM autores WHERE ...)
 *
 * ─────────────────────────────────────────────────────────
 *  CONSULTAS PERSONALIZADAS con @Query (JPQL)
 * ─────────────────────────────────────────────────────────
 *
 *  JPQL (Java Persistence Query Language) es como SQL
 *  pero usando nombres de clases/campos Java en vez de tablas/columnas.
 *
 *  JPQL: "FROM Autor a WHERE a.nombre LIKE %:nombre%"
 *  SQL:  "SELECT * FROM autores WHERE nombre LIKE '%valor%'"
 *
 *  nativeQuery = true → SQL nativo de la BD (no JPQL)
 */
@Repository
public interface AutorRepository extends JpaRepository<Autor, Long> {

    // Query Method: Spring genera el SQL automáticamente por el nombre
    Optional<Autor> findByNombreAndApellido(String nombre, String apellido);

    // Busca autores cuyo nombre O apellido contenga el texto (insensible a mayúsculas)
    List<Autor> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
            String nombre, String apellido);

    // Busca por nacionalidad
    List<Autor> findByNacionalidadIgnoreCase(String nacionalidad);

    // Comprueba si ya existe un autor con ese nombre y apellido
    boolean existsByNombreAndApellido(String nombre, String apellido);

    /**
     * Consulta JPQL personalizada.
     * Busca autores que tengan al menos un libro.
     * COUNT(l) > 0 → tiene libros
     *
     * @Query con JPQL: usamos nombres de entidades Java, no tablas SQL.
     */
    @Query("SELECT a FROM Autor a WHERE SIZE(a.libros) > 0 ORDER BY a.apellido")
    List<Autor> findAutoresConLibros();

    /**
     * Consulta JPQL con parámetro nombrado (:texto).
     * Busca en nombre o apellido.
     */
    @Query("SELECT a FROM Autor a WHERE " +
           "LOWER(a.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(a.apellido) LIKE LOWER(CONCAT('%', :texto, '%'))")
    List<Autor> buscarPorTexto(@Param("texto") String texto);

}

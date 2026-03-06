package com.ejemplo.biblioteca.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * ╔══════════════════════════════════════════════╗
 * ║         ENTIDAD JPA: AUTOR                  ║
 * ╚══════════════════════════════════════════════╝
 *
 * @Entity → Le dice a JPA que esta clase representa una tabla en BD.
 *            Hibernate creará automáticamente la tabla "autores".
 *
 * @Table  → Personaliza el nombre de la tabla en la BD.
 *            Sin esta anotación, usa el nombre de la clase.
 *
 * Las anotaciones de Lombok evitan escribir getters/setters/constructores:
 * @Data          → genera getters, setters, equals, hashCode, toString
 * @Builder       → patrón Builder: Autor.builder().nombre("García").build()
 * @NoArgsConstructor → constructor sin parámetros (requerido por JPA)
 * @AllArgsConstructor → constructor con todos los parámetros
 *
 * ─────────────────────────────────────────────
 *  RELACIÓN: Autor → Libros (OneToMany)
 * ─────────────────────────────────────────────
 *  Un autor puede tener MUCHOS libros.
 *  En la tabla "libros" habrá una columna "autor_id" (clave foránea).
 *
 *  mappedBy = "autor" → le dice a JPA que la relación ya está mapeada
 *                        en el campo "autor" de la entidad Libro.
 *
 *  cascade = ALL → si eliminas un autor, se eliminan sus libros también.
 *  orphanRemoval  → elimina libros huérfanos (sin autor asignado).
 *
 * @JsonIgnore → evita recursión infinita al serializar a JSON.
 *               Sin esto: Autor → [Libro → Autor → [Libro → ...]]] ∞
 */
@Entity
@Table(name = "autores")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Autor {

    /**
     * @Id         → Esta columna es la clave primaria de la tabla.
     * @GeneratedValue → El ID se genera automáticamente.
     *   IDENTITY  → usa auto-increment de la BD (1, 2, 3, ...)
     *   SEQUENCE  → usa una secuencia de BD
     *   AUTO      → Spring elige la estrategia según la BD
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * @Column → configura la columna en la BD.
     *   nullable = false → NOT NULL en la BD.
     *   length = 100     → VARCHAR(100).
     *
     * Si no pones @Column, Spring usa valores por defecto:
     * nullable=true, length=255.
     */
    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(length = 100)
    private String nacionalidad;

    @Column(columnDefinition = "TEXT")
    private String biografia;

    /**
     * Relación bidireccional: Autor tiene muchos Libros.
     *
     * @OneToMany → Un autor tiene muchos libros.
     * mappedBy   → La relación está controlada desde Libro.autor
     * cascade    → Las operaciones se propagan a los libros hijos
     * fetch      → LAZY (por defecto): los libros NO se cargan hasta necesitarlos
     *              EAGER: los carga inmediatamente con el autor
     */
    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore // Evitar recursión infinita en la serialización JSON
    @Builder.Default
    private List<Libro> libros = new ArrayList<>();

}

package com.ejemplo.biblioteca.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ╔══════════════════════════════════════════════╗
 * ║          ENTIDAD JPA: LIBRO                 ║
 * ╚══════════════════════════════════════════════╝
 *
 * La entidad más importante del sistema.
 * Demuestra varios tipos de columnas y relaciones.
 *
 * ─────────────────────────────────────────────
 *  RELACIONES
 * ─────────────────────────────────────────────
 *
 *  Libro → Autor     (ManyToOne): Muchos libros → un autor
 *  Libro → Categoria (ManyToOne): Muchos libros → una categoría
 *  Libro → Prestamos (OneToMany): Un libro → muchos préstamos
 *
 *  En base de datos, ManyToOne crea una columna de clave foránea:
 *  tabla "libros" tendrá columnas: autor_id, categoria_id
 */
@Entity
@Table(name = "libros")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    /**
     * ISBN: código único internacional de libro.
     * unique = true → no pueden existir dos libros con el mismo ISBN.
     */
    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(name = "anio_publicacion")
    private Integer anioPublicacion;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    /**
     * BigDecimal para precios: más preciso que double/float.
     * precision = 10 → total de dígitos
     * scale = 2     → dígitos decimales (ej: 29.99)
     */
    @Column(precision = 10, scale = 2)
    private BigDecimal precio;

    /**
     * Stock de ejemplares disponibles para préstamo.
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer stockTotal = 1;

    @Column(nullable = false)
    @Builder.Default
    private Integer stockDisponible = 1;

    /**
     * URL o ruta de la imagen de portada.
     */
    @Column(length = 500)
    private String imagenPortada;

    /**
     * @CreationTimestamp → Hibernate rellena este campo
     *                       automáticamente cuando se inserta el registro.
     *
     * @UpdateTimestamp   → Se actualiza automáticamente en cada UPDATE.
     *
     * @Column(updatable = false) → La BD nunca actualiza este campo.
     */
    @CreationTimestamp
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // ──────────────────────────────────────────────────────
    // RELACIONES
    // ──────────────────────────────────────────────────────

    /**
     * @ManyToOne → Muchos libros pertenecen a un autor.
     *
     * @JoinColumn → Define la columna de clave foránea en esta tabla.
     *   name = "autor_id"   → nombre de la columna FK en BD
     *   nullable = false    → el libro SIEMPRE debe tener un autor
     *
     * fetch = LAZY (carga perezosa):
     *   El autor NO se carga cuando cargamos el libro.
     *   Solo se carga cuando accedemos a libro.getAutor()
     *   Esto mejora el rendimiento.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id", nullable = false)
    private Autor autor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    /**
     * Un libro puede tener múltiples préstamos (historial).
     */
    @OneToMany(mappedBy = "libro", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Prestamo> prestamos = new ArrayList<>();

    // ──────────────────────────────────────────────────────
    // MÉTODOS DE NEGOCIO (lógica dentro de la entidad)
    // ──────────────────────────────────────────────────────

    /**
     * Verifica si el libro está disponible para préstamo.
     * Lógica de negocio encapsulada en la entidad.
     */
    public boolean estaDisponible() {
        return stockDisponible != null && stockDisponible > 0;
    }

    /**
     * Reduce el stock al prestar un libro.
     */
    public void prestar() {
        if (!estaDisponible()) {
            throw new IllegalStateException("No hay ejemplares disponibles del libro: " + titulo);
        }
        this.stockDisponible--;
    }

    /**
     * Aumenta el stock al devolver un libro.
     */
    public void devolver() {
        if (this.stockDisponible >= this.stockTotal) {
            throw new IllegalStateException("El stock ya está al máximo para el libro: " + titulo);
        }
        this.stockDisponible++;
    }

}

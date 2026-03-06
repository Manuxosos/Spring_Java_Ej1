package com.ejemplo.biblioteca.entity;

import com.ejemplo.biblioteca.entity.enums.EstadoPrestamo;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ╔══════════════════════════════════════════════╗
 * ║         ENTIDAD JPA: PRÉSTAMO               ║
 * ╚══════════════════════════════════════════════╝
 *
 * Registra cada vez que un usuario toma prestado un libro.
 * Es la entidad de "relación" entre Usuario y Libro.
 *
 * Diagrama de relaciones:
 *
 *   Usuario ──────────── Prestamo ──────────── Libro
 *     1          *           *          1
 *
 * Un usuario puede tener muchos préstamos.
 * Un libro puede aparecer en muchos préstamos (historial).
 * Pero cada préstamo pertenece a un usuario y a un libro.
 */
@Entity
@Table(name = "prestamos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Relación ManyToOne con Usuario.
     * La tabla prestamos tendrá la columna usuario_id.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /**
     * Relación ManyToOne con Libro.
     * La tabla prestamos tendrá la columna libro_id.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "libro_id", nullable = false)
    private Libro libro;

    @CreationTimestamp
    @Column(name = "fecha_prestamo", updatable = false)
    private LocalDateTime fechaPrestamo;

    /**
     * Fecha límite de devolución (acordada al hacer el préstamo).
     */
    @Column(name = "fecha_limite_devolucion", nullable = false)
    private LocalDate fechaLimiteDevolucion;

    /**
     * Fecha real de devolución (se rellena cuando el usuario devuelve).
     * null = todavía no devuelto.
     */
    @Column(name = "fecha_devolucion_real")
    private LocalDateTime fechaDevolucionReal;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EstadoPrestamo estado = EstadoPrestamo.ACTIVO;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    // ──────────────────────────────────────────────────────
    // MÉTODOS DE NEGOCIO
    // ──────────────────────────────────────────────────────

    /**
     * Marca el préstamo como devuelto.
     */
    public void registrarDevolucion() {
        this.estado = EstadoPrestamo.DEVUELTO;
        this.fechaDevolucionReal = LocalDateTime.now();
    }

    /**
     * Comprueba si el préstamo está vencido.
     * Útil para un proceso batch que marque los vencidos.
     */
    public boolean estaVencido() {
        return estado == EstadoPrestamo.ACTIVO &&
               LocalDate.now().isAfter(fechaLimiteDevolucion);
    }

}

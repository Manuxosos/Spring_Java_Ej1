package com.ejemplo.biblioteca.repository;

import com.ejemplo.biblioteca.entity.Prestamo;
import com.ejemplo.biblioteca.entity.enums.EstadoPrestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio para Préstamos.
 * Incluye consultas útiles para gestión de la biblioteca.
 */
@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    // Préstamos de un usuario específico
    List<Prestamo> findByUsuarioId(Long usuarioId);

    // Préstamos activos de un usuario
    List<Prestamo> findByUsuarioIdAndEstado(Long usuarioId, EstadoPrestamo estado);

    // Historial de préstamos de un libro
    List<Prestamo> findByLibroId(Long libroId);

    // Todos los préstamos con un estado determinado
    List<Prestamo> findByEstado(EstadoPrestamo estado);

    // Comprueba si el usuario tiene ya un préstamo activo del mismo libro
    boolean existsByUsuarioIdAndLibroIdAndEstado(Long usuarioId, Long libroId, EstadoPrestamo estado);

    /**
     * Préstamos vencidos: activos cuya fecha límite ya pasó.
     * Útil para un proceso automático que marque los vencidos.
     */
    @Query("SELECT p FROM Prestamo p WHERE p.estado = 'ACTIVO' AND p.fechaLimiteDevolucion < :hoy")
    List<Prestamo> findPrestamosVencidos(@Param("hoy") LocalDate hoy);

    // Contar préstamos activos por usuario (para límite de préstamos)
    long countByUsuarioIdAndEstado(Long usuarioId, EstadoPrestamo estado);

}

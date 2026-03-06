package com.ejemplo.biblioteca.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para Libro.
 *
 * Incluye información "desnormalizada" del autor y categoría
 * para que el cliente no tenga que hacer peticiones adicionales.
 * Esto es el patrón "embedded" o "flattened".
 */
@Data
@Builder
public class LibroResponseDTO {
    private Long id;
    private String titulo;
    private String isbn;
    private Integer anioPublicacion;
    private String descripcion;
    private BigDecimal precio;
    private Integer stockTotal;
    private Integer stockDisponible;
    private boolean disponible;
    private String imagenPortada;
    private LocalDateTime fechaCreacion;

    // Información del autor (evitamos exponer el objeto Autor completo)
    private Long autorId;
    private String autorNombre;
    private String autorApellido;

    // Información de la categoría
    private Long categoriaId;
    private String categoriaNombre;
}

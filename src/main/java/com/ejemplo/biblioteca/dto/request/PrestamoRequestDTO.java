package com.ejemplo.biblioteca.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

/**
 * DTO para crear un nuevo préstamo.
 */
@Data
public class PrestamoRequestDTO {

    @NotNull(message = "El ID del libro es obligatorio")
    @Positive(message = "El ID del libro debe ser positivo")
    private Long libroId;

    /**
     * Fecha límite de devolución.
     * @Future → debe ser una fecha en el futuro
     */
    @NotNull(message = "La fecha límite de devolución es obligatoria")
    @Future(message = "La fecha límite de devolución debe ser en el futuro")
    private LocalDate fechaLimiteDevolucion;

    private String observaciones;

}

package com.ejemplo.biblioteca.dto.response;

import com.ejemplo.biblioteca.entity.enums.EstadoPrestamo;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class PrestamoResponseDTO {
    private Long id;
    private Long usuarioId;
    private String usuarioNombre;
    private String usuarioEmail;
    private Long libroId;
    private String libroTitulo;
    private String libroIsbn;
    private LocalDateTime fechaPrestamo;
    private LocalDate fechaLimiteDevolucion;
    private LocalDateTime fechaDevolucionReal;
    private EstadoPrestamo estado;
    private String observaciones;
    private boolean vencido;
}

package com.ejemplo.biblioteca.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO para crear o actualizar un libro.
 *
 * Demuestra diferentes tipos de validaciones:
 * - @NotBlank para texto
 * - @Min/@Max para números
 * - @DecimalMin/@DecimalMax para decimales
 * - @Positive para positivos
 * - Pattern para ISBN
 */
@Data
public class LibroRequestDTO {

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 1, max = 200, message = "El título debe tener entre 1 y 200 caracteres")
    private String titulo;

    @NotBlank(message = "El ISBN es obligatorio")
    @Pattern(regexp = "^(?:ISBN(?:-13)?:? )?(?=[0-9]{13}$|(?=(?:[0-9]+[- ]){4})[- 0-9]{17}$)97[89][- ]?[0-9]{1,5}[- ]?[0-9]+[- ]?[0-9]+[- ]?[0-9]$|^[0-9]{10}$",
             message = "El ISBN no tiene un formato válido. Ejemplo: 9780061965784 o 978-0-06-196578-4")
    private String isbn;

    @Min(value = 1000, message = "El año debe ser mayor a 1000")
    @Max(value = 2030, message = "El año no puede ser mayor a 2030")
    private Integer anioPublicacion;

    private String descripcion;

    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor que 0")
    @DecimalMax(value = "9999.99", message = "El precio no puede superar 9999.99")
    private BigDecimal precio;

    @Positive(message = "El stock total debe ser positivo")
    private Integer stockTotal;

    private String imagenPortada;

    @NotNull(message = "El ID del autor es obligatorio")
    @Positive(message = "El ID del autor debe ser un número positivo")
    private Long autorId;

    @Positive(message = "El ID de la categoría debe ser un número positivo")
    private Long categoriaId;

}

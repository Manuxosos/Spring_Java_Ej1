package com.ejemplo.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          DTO (Data Transfer Object)                         ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * ¿Por qué DTOs en vez de usar directamente la entidad?
 *
 * 1. SEGURIDAD: no exponemos campos sensibles (ej: password, ids internos)
 * 2. CONTROL: decidimos qué campos acepta la API y cuáles devuelve
 * 3. VALIDACIÓN: anotamos los campos con reglas de validación
 * 4. DESACOPLAMIENTO: los clientes no conocen la estructura interna
 * 5. VERSIONING: podemos cambiar la entidad sin romper la API
 *
 * Flujo Request:
 *   JSON recibido → AutorRequestDTO (validado) → Autor (entidad) → BD
 *
 * Flujo Response:
 *   BD → Autor (entidad) → AutorResponseDTO → JSON enviado
 *
 * ─────────────────────────────────────────────────────────────
 *  ANOTACIONES DE VALIDACIÓN (Bean Validation / Jakarta)
 * ─────────────────────────────────────────────────────────────
 *
 *  @NotNull    → el campo no puede ser null
 *  @NotBlank   → no puede ser null, vacío ni solo espacios
 *  @NotEmpty   → no puede ser null ni vacío (pero sí espacios)
 *  @Size       → longitud mínima y/o máxima
 *  @Min/@Max   → valor numérico mínimo/máximo
 *  @Email      → debe ser un email válido
 *  @Pattern    → debe cumplir una expresión regular
 *  @Positive   → debe ser un número positivo (> 0)
 *  @Future     → fecha en el futuro
 *  @Past       → fecha en el pasado
 *
 *  Se activan poniendo @Valid en el parámetro del controlador:
 *  public ResponseEntity<?> crear(@Valid @RequestBody AutorRequestDTO dto)
 *
 *  Si falla la validación, Spring lanza MethodArgumentNotValidException
 *  y nuestro GlobalExceptionHandler la captura y devuelve 400 Bad Request.
 */
@Data
public class AutorRequestDTO {

    @NotBlank(message = "El nombre del autor es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido del autor es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    private String apellido;

    @Size(max = 100, message = "La nacionalidad no puede superar 100 caracteres")
    private String nacionalidad;

    private String biografia;

}

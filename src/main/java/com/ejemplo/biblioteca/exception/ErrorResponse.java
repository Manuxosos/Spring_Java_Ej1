package com.ejemplo.biblioteca.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          ESTRUCTURA DE RESPUESTA DE ERROR                   ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Cuando ocurre un error, en vez de que Spring devuelva su formato
 * por defecto (poco legible), devolvemos este objeto estructurado.
 *
 * Ejemplo de respuesta JSON de error:
 * {
 *   "timestamp": "2024-01-15T10:30:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "mensaje": "Libro con id '99' no encontrado",
 *   "ruta": "/api/libros/99"
 * }
 *
 * Para errores de validación, incluimos el mapa de campos erróneos:
 * {
 *   "timestamp": "2024-01-15T10:30:00",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "mensaje": "Error de validación",
 *   "erroresValidacion": {
 *     "titulo": "El título es obligatorio",
 *     "isbn": "El ISBN no tiene un formato válido"
 *   }
 * }
 *
 * @JsonInclude(NON_NULL) → no serializa campos null en el JSON.
 * El campo erroresValidacion solo aparece cuando hay errores de validación.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String mensaje;
    private String ruta;

    // Solo presente en errores de validación
    private Map<String, String> erroresValidacion;

}

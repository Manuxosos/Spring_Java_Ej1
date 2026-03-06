package com.ejemplo.biblioteca.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          EXCEPCIÓN PERSONALIZADA: Recurso No Encontrado     ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Se lanza cuando se intenta acceder a un recurso que no existe.
 * Ejemplo: GET /api/libros/999 y el libro 999 no existe.
 *
 * @ResponseStatus → le dice a Spring qué código HTTP devolver.
 *   HttpStatus.NOT_FOUND = 404
 *
 * RuntimeException → no obliga a declarar "throws" en los métodos.
 * Checked exceptions (que extienden Exception) sí lo requieren.
 *
 * En el GlobalExceptionHandler la capturamos para dar
 * una respuesta JSON más detallada.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String mensaje) {
        super(mensaje);
    }

    /**
     * Constructor conveniente para el mensaje más común:
     * "Libro con id 5 no encontrado"
     */
    public ResourceNotFoundException(String recurso, String campo, Object valor) {
        super(String.format("%s con %s '%s' no encontrado", recurso, campo, valor));
    }

}

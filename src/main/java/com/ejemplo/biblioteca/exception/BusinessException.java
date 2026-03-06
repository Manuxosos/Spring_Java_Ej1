package com.ejemplo.biblioteca.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Excepción para reglas de negocio violadas.
 *
 * Ejemplos:
 * - Intentar prestar un libro que ya está prestado
 * - Usuario con más de 3 préstamos activos
 * - Intentar registrar un email ya existente
 *
 * Devuelve HTTP 400 Bad Request.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {

    public BusinessException(String mensaje) {
        super(mensaje);
    }

}

package com.ejemplo.biblioteca.entity.enums;

/**
 * Estados posibles de un préstamo de libro.
 *
 * ACTIVO    → El libro está prestado y no ha sido devuelto
 * DEVUELTO  → El libro fue devuelto correctamente
 * VENCIDO   → El plazo de devolución expiró sin devolver el libro
 */
public enum EstadoPrestamo {
    ACTIVO,
    DEVUELTO,
    VENCIDO
}

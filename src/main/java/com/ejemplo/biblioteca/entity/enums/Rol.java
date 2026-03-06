package com.ejemplo.biblioteca.entity.enums;

/**
 * Enum de roles de usuario en el sistema.
 *
 * Spring Security usa estos roles para controlar el acceso:
 * - ADMIN: puede crear, editar y eliminar libros, autores, categorías
 * - USUARIO: solo puede ver y realizar préstamos
 *
 * Convenio: los roles en Spring Security llevan el prefijo "ROLE_"
 * cuando se usan en hasRole(), pero aquí guardamos solo el nombre.
 */
public enum Rol {
    ROLE_ADMIN,
    ROLE_USUARIO
}

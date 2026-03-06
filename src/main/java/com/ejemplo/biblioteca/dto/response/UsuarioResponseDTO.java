package com.ejemplo.biblioteca.dto.response;

import com.ejemplo.biblioteca.entity.enums.Rol;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO de respuesta para Usuario.
 *
 * IMPORTANTE: NO incluimos el campo 'password'.
 * Nunca se debe enviar la contraseña (ni hasheada) al cliente.
 */
@Data
@Builder
public class UsuarioResponseDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String email;
    private Rol rol;
    private Boolean activo;
    private LocalDateTime fechaRegistro;
    private Integer prestamosActivos;
}

package com.ejemplo.biblioteca.dto.response;

import com.ejemplo.biblioteca.entity.enums.Rol;
import lombok.Builder;
import lombok.Data;

/**
 * DTO de respuesta para el login.
 *
 * El cliente recibe el token JWT y debe guardarlo
 * para enviarlo en peticiones futuras:
 * Header: Authorization: Bearer <token>
 */
@Data
@Builder
public class LoginResponseDTO {
    private String token;
    private String tipo;          // "Bearer"
    private Long usuarioId;
    private String email;
    private String nombre;
    private Rol rol;
    private Long expiracion;      // timestamp de expiración en ms
}

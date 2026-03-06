package com.ejemplo.biblioteca.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * DTO para registrar un nuevo usuario.
 *
 * El campo 'password' solo viene en el REQUEST (creación).
 * NUNCA se devuelve en el RESPONSE (por seguridad).
 */
@Data
public class UsuarioRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    private String apellido;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    @Size(max = 150, message = "El email no puede superar 150 caracteres")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).*$",
        message = "La contraseña debe tener al menos una mayúscula, una minúscula y un número"
    )
    private String password;

}

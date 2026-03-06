package com.ejemplo.biblioteca.controller;

import com.ejemplo.biblioteca.dto.request.LoginRequestDTO;
import com.ejemplo.biblioteca.dto.request.UsuarioRequestDTO;
import com.ejemplo.biblioteca.dto.response.LoginResponseDTO;
import com.ejemplo.biblioteca.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          CONTROLADOR REST: AUTENTICACIÓN                    ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * @RestController → Combina @Controller + @ResponseBody.
 *   Todos los métodos devuelven datos en el cuerpo de la respuesta
 *   (JSON por defecto), en vez de una vista (HTML/Thymeleaf).
 *
 * @RequestMapping → Prefijo de URL para todos los endpoints de esta clase.
 *   Todos los endpoints de este controlador empezarán con /api/auth
 *
 * @Tag → Anotación de Swagger para agrupar endpoints en la documentación.
 *
 * Endpoints de este controlador (PÚBLICOS, no requieren token):
 *   POST /api/auth/registro → registrar nuevo usuario
 *   POST /api/auth/login    → iniciar sesión, obtener JWT
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Endpoints para registro e inicio de sesión")
public class AuthController {

    private final AuthService authService;

    /**
     * Registrar nuevo usuario.
     *
     * @PostMapping("/registro") → responde a POST /api/auth/registro
     *
     * @Valid → activa la validación del DTO.
     *   Si el DTO tiene errores → 400 Bad Request automáticamente.
     *
     * @RequestBody → Spring deserializa el JSON del cuerpo de la petición
     *   al objeto Java UsuarioRequestDTO.
     *
     * ResponseEntity<T> → nos da control total sobre la respuesta HTTP:
     *   - código de estado (200, 201, 400, etc.)
     *   - headers
     *   - cuerpo de la respuesta
     *
     * HttpStatus.CREATED = 201 → convenio REST para recursos creados.
     *
     * Ejemplo de petición:
     * POST /api/auth/registro
     * Content-Type: application/json
     * {
     *   "nombre": "Juan",
     *   "apellido": "García",
     *   "email": "juan@email.com",
     *   "password": "MiPassword1"
     * }
     */
    @PostMapping("/registro")
    @Operation(summary = "Registrar nuevo usuario",
               description = "Crea una cuenta nueva y devuelve un JWT token")
    public ResponseEntity<LoginResponseDTO> registro(@Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(dto));
    }

    /**
     * Iniciar sesión.
     *
     * @PostMapping → POST /api/auth/login
     *
     * Si las credenciales son incorrectas, BadCredentialsException
     * es capturada por GlobalExceptionHandler → 401 Unauthorized.
     *
     * Ejemplo de petición:
     * POST /api/auth/login
     * {
     *   "email": "admin@biblioteca.com",
     *   "password": "Admin1234"
     * }
     *
     * Respuesta exitosa:
     * {
     *   "token": "eyJhbGciOiJIUzI1NiJ9...",
     *   "tipo": "Bearer",
     *   "email": "admin@biblioteca.com",
     *   ...
     * }
     */
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión",
               description = "Autentica al usuario y devuelve un JWT token")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

}

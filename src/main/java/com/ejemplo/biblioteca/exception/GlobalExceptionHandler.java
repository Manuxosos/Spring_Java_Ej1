package com.ejemplo.biblioteca.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          MANEJADOR GLOBAL DE EXCEPCIONES                    ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * @RestControllerAdvice → Este componente "intercepta" las excepciones
 *   lanzadas por cualquier @RestController antes de que lleguen al cliente.
 *   Es una combinación de @ControllerAdvice + @ResponseBody.
 *
 * Sin esto: Spring devuelve una respuesta de error genérica y poco útil.
 * Con esto: controlamos exactamente qué JSON devolvemos en cada error.
 *
 * Funciona así:
 *   Controller lanza excepción
 *       ↓
 *   Spring busca un @ExceptionHandler que la maneje
 *       ↓
 *   Ejecuta el método correspondiente
 *       ↓
 *   Devuelve ResponseEntity con código HTTP y cuerpo JSON
 *
 * @Slf4j → Lombok genera automáticamente un logger:
 *   private static final Logger log = LoggerFactory.getLogger(this.class);
 *   Se usa como: log.error("mensaje"), log.warn(), log.info(), log.debug()
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Maneja errores de validación (@Valid).
     *
     * Se lanza cuando los datos del request no pasan las validaciones:
     * @NotBlank, @Email, @Size, etc.
     *
     * Devuelve 400 Bad Request con el mapa de errores por campo.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarErroresValidacion(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        // Extraemos todos los errores de validación campo por campo
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String campo = ((FieldError) error).getField();
            String mensaje = error.getDefaultMessage();
            errores.put(campo, mensaje);
        });

        log.warn("Error de validación en {}: {}", request.getRequestURI(), errores);

        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Error de Validación")
                .mensaje("Los datos enviados no son válidos")
                .ruta(request.getRequestURI())
                .erroresValidacion(errores)
                .build();

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Maneja recursos no encontrados (404).
     * Se lanza desde los servicios cuando no existe el recurso pedido.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> manejarRecursoNoEncontrado(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        log.warn("Recurso no encontrado: {}", ex.getMessage());

        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error("No Encontrado")
                .mensaje(ex.getMessage())
                .ruta(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Maneja violaciones de reglas de negocio (400).
     * Ejemplo: prestar un libro sin stock disponible.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> manejarExcepcionNegocio(
            BusinessException ex,
            HttpServletRequest request) {

        log.warn("Regla de negocio violada: {}", ex.getMessage());

        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Error de Negocio")
                .mensaje(ex.getMessage())
                .ruta(request.getRequestURI())
                .build();

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Maneja credenciales incorrectas (401).
     * Spring Security la lanza cuando el email/password son incorrectos.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> manejarCredencialesIncorrectas(
            BadCredentialsException ex,
            HttpServletRequest request) {

        log.warn("Intento de login fallido desde: {}", request.getRemoteAddr());

        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .error("No Autorizado")
                .mensaje("Email o contraseña incorrectos")
                .ruta(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    /**
     * Maneja acceso denegado (403).
     * Se lanza cuando el usuario está autenticado pero no tiene permisos.
     * Ejemplo: un USUARIO intenta acceder a un endpoint de ADMIN.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> manejarAccesoDenegado(
            AccessDeniedException ex,
            HttpServletRequest request) {

        log.warn("Acceso denegado a {}: {}", request.getRequestURI(), ex.getMessage());

        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.FORBIDDEN.value())
                .error("Acceso Denegado")
                .mensaje("No tienes permisos para acceder a este recurso")
                .ruta(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    /**
     * Captura CUALQUIER otra excepción no manejada (500).
     *
     * Es el "catch-all" de seguridad.
     * Evita que errores internos inesperados expongan detalles técnicos.
     * En producción, solo logueamos el error real; al cliente le damos
     * un mensaje genérico.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarExcepcionGeneral(
            Exception ex,
            HttpServletRequest request) {

        // Logueamos el error completo con stack trace para debugging
        log.error("Error interno en {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Error Interno del Servidor")
                .mensaje("Ha ocurrido un error inesperado. Por favor, contacta al administrador.")
                .ruta(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

}

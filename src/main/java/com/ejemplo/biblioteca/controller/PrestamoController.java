package com.ejemplo.biblioteca.controller;

import com.ejemplo.biblioteca.dto.request.PrestamoRequestDTO;
import com.ejemplo.biblioteca.dto.response.PrestamoResponseDTO;
import com.ejemplo.biblioteca.service.PrestamoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          CONTROLADOR REST: PRÉSTAMOS                        ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Demuestra endpoints con autenticación requerida:
 * - Cualquier usuario autenticado puede crear préstamos y ver los suyos
 * - Solo ADMIN puede ver todos los préstamos y procesar vencidos
 *
 * Todos los endpoints aquí requieren JWT (isAuthenticated()).
 */
@RestController
@RequestMapping("/api/prestamos")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Préstamos", description = "Gestión de préstamos de libros")
public class PrestamoController {

    private final PrestamoService prestamoService;

    /**
     * GET /api/prestamos → Todos los préstamos (solo ADMIN).
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar todos los préstamos", description = "Solo administradores")
    public ResponseEntity<List<PrestamoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(prestamoService.obtenerTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener préstamo por ID", description = "Solo administradores")
    public ResponseEntity<PrestamoResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.obtenerPorId(id));
    }

    /**
     * GET /api/prestamos/mis-prestamos → Préstamos del usuario autenticado.
     * Cualquier usuario autenticado puede ver sus propios préstamos.
     */
    @GetMapping("/mis-prestamos")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Ver mis préstamos activos e histórico")
    public ResponseEntity<List<PrestamoResponseDTO>> misPrestamos() {
        return ResponseEntity.ok(prestamoService.obtenerMisPrestamos());
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Préstamos de un usuario específico", description = "Solo administradores")
    public ResponseEntity<List<PrestamoResponseDTO>> porUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(prestamoService.obtenerPrestamosPorUsuario(usuarioId));
    }

    @GetMapping("/vencidos")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar préstamos vencidos", description = "Solo administradores")
    public ResponseEntity<List<PrestamoResponseDTO>> vencidos() {
        return ResponseEntity.ok(prestamoService.obtenerVencidos());
    }

    /**
     * POST /api/prestamos → Crear un nuevo préstamo.
     * El usuario que hace el préstamo se obtiene del JWT (no del body).
     * Cualquier usuario autenticado puede hacer préstamos.
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Solicitar un préstamo de libro",
               description = "El préstamo se asigna al usuario autenticado")
    public ResponseEntity<PrestamoResponseDTO> crearPrestamo(
            @Valid @RequestBody PrestamoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prestamoService.crearPrestamo(dto));
    }

    /**
     * PATCH /api/prestamos/{id}/devolver → Devolver un libro.
     *
     * Usamos PATCH (actualización parcial) en vez de PUT (actualización completa).
     * Solo actualizamos el estado y fecha de devolución.
     */
    @PatchMapping("/{id}/devolver")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Devolver un libro prestado")
    public ResponseEntity<PrestamoResponseDTO> devolverLibro(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.devolverLibro(id));
    }

    /**
     * POST /api/prestamos/procesar-vencidos → Actualiza préstamos vencidos.
     * En producción esto se ejecutaría con @Scheduled (tarea programada).
     * Aquí lo exponemos como endpoint para demostración.
     */
    @PostMapping("/procesar-vencidos")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Marcar préstamos vencidos",
               description = "Actualiza el estado de préstamos cuyo plazo expiró")
    public ResponseEntity<String> procesarVencidos() {
        int cantidad = prestamoService.marcarPrestamosVencidos();
        return ResponseEntity.ok(cantidad + " préstamo(s) marcado(s) como vencidos");
    }

}

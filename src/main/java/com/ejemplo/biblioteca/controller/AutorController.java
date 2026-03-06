package com.ejemplo.biblioteca.controller;

import com.ejemplo.biblioteca.dto.request.AutorRequestDTO;
import com.ejemplo.biblioteca.dto.response.AutorResponseDTO;
import com.ejemplo.biblioteca.service.AutorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
 * ║          CONTROLADOR REST: AUTOR                            ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Demuestra el patrón CRUD completo de una API REST:
 *
 *   GET    /api/autores         → listar todos
 *   GET    /api/autores/{id}    → obtener uno por ID
 *   GET    /api/autores/buscar  → buscar por texto
 *   POST   /api/autores         → crear (solo ADMIN)
 *   PUT    /api/autores/{id}    → actualizar (solo ADMIN)
 *   DELETE /api/autores/{id}    → eliminar (solo ADMIN)
 *
 * Convenciones REST de códigos HTTP:
 *   200 OK        → lectura exitosa (GET)
 *   201 Created   → creación exitosa (POST)
 *   204 No Content → eliminación exitosa (DELETE)
 *   400 Bad Request → datos inválidos
 *   401 Unauthorized → no autenticado
 *   403 Forbidden → sin permisos
 *   404 Not Found → recurso no existe
 *
 * @PreAuthorize → Seguridad a nivel de método (requiere @EnableMethodSecurity).
 *   hasRole('ADMIN')     → solo usuarios con ROLE_ADMIN
 *   hasAnyRole(...)      → cualquiera de los roles listados
 *   isAuthenticated()    → cualquier usuario autenticado
 *   permitAll()          → cualquiera
 *
 * @SecurityRequirement → Indica en Swagger que el endpoint requiere JWT.
 */
@RestController
@RequestMapping("/api/autores")
@RequiredArgsConstructor
@Tag(name = "Autores", description = "Gestión de autores de libros")
public class AutorController {

    private final AutorService autorService;

    /**
     * GET /api/autores → Lista todos los autores.
     * Público: no requiere token.
     */
    @GetMapping
    @Operation(summary = "Listar todos los autores")
    public ResponseEntity<List<AutorResponseDTO>> listarTodos() {
        return ResponseEntity.ok(autorService.obtenerTodos());
    }

    /**
     * GET /api/autores/{id} → Obtiene un autor por su ID.
     *
     * @PathVariable → extrae el {id} de la URL.
     *   GET /api/autores/5 → id = 5L
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener autor por ID")
    public ResponseEntity<AutorResponseDTO> obtenerPorId(
            @Parameter(description = "ID del autor") @PathVariable Long id) {
        return ResponseEntity.ok(autorService.obtenerPorId(id));
    }

    /**
     * GET /api/autores/buscar?q=García → Busca por nombre/apellido.
     *
     * @RequestParam → extrae parámetros de la query string (?q=...).
     *   required = false → el parámetro es opcional.
     *   defaultValue    → valor por defecto si no se envía.
     */
    @GetMapping("/buscar")
    @Operation(summary = "Buscar autores por nombre o apellido")
    public ResponseEntity<List<AutorResponseDTO>> buscar(
            @Parameter(description = "Texto a buscar")
            @RequestParam String q) {
        return ResponseEntity.ok(autorService.buscarPorTexto(q));
    }

    @GetMapping("/nacionalidad/{nacionalidad}")
    @Operation(summary = "Obtener autores por nacionalidad")
    public ResponseEntity<List<AutorResponseDTO>> porNacionalidad(
            @PathVariable String nacionalidad) {
        return ResponseEntity.ok(autorService.obtenerPorNacionalidad(nacionalidad));
    }

    @GetMapping("/con-libros")
    @Operation(summary = "Obtener autores que tienen libros publicados")
    public ResponseEntity<List<AutorResponseDTO>> conLibros() {
        return ResponseEntity.ok(autorService.obtenerAutoresConLibros());
    }

    /**
     * POST /api/autores → Crea un nuevo autor.
     * Solo ADMIN puede crear autores.
     *
     * @PreAuthorize("hasRole('ADMIN')") → Spring verifica el rol
     *   ANTES de ejecutar el método.
     *   Si no tiene rol ADMIN → 403 Forbidden.
     *
     * @Valid @RequestBody → deserializa el JSON y valida las anotaciones.
     *
     * ResponseEntity.status(201).body(...) → HTTP 201 Created con cuerpo.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Crear nuevo autor", description = "Solo administradores")
    public ResponseEntity<AutorResponseDTO> crear(@Valid @RequestBody AutorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(autorService.crear(dto));
    }

    /**
     * PUT /api/autores/{id} → Actualiza un autor completo.
     *
     * Convenio REST:
     * PUT  → reemplaza el recurso completo (todos los campos)
     * PATCH → actualización parcial (solo los campos enviados)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Actualizar autor", description = "Solo administradores")
    public ResponseEntity<AutorResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody AutorRequestDTO dto) {
        return ResponseEntity.ok(autorService.actualizar(id, dto));
    }

    /**
     * DELETE /api/autores/{id} → Elimina un autor.
     * HTTP 204 No Content → eliminación exitosa, sin cuerpo en la respuesta.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Eliminar autor", description = "Solo administradores")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        autorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}

package com.ejemplo.biblioteca.controller;

import com.ejemplo.biblioteca.dto.request.LibroRequestDTO;
import com.ejemplo.biblioteca.dto.response.LibroResponseDTO;
import com.ejemplo.biblioteca.service.LibroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          CONTROLADOR REST: LIBRO                            ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Demuestra paginación en APIs REST.
 *
 * La paginación es esencial en APIs reales:
 * - Evita cargar millones de registros de una vez
 * - Mejora el rendimiento y la experiencia de usuario
 * - Es el estándar en APIs modernas
 *
 * Respuesta paginada de ejemplo:
 * {
 *   "content": [...],       ← los libros de esta página
 *   "pageable": {...},      ← info de paginación
 *   "totalElements": 150,   ← total de libros
 *   "totalPages": 15,       ← total de páginas
 *   "first": true,          ← ¿es la primera página?
 *   "last": false,          ← ¿es la última?
 *   "size": 10,             ← elementos por página
 *   "number": 0             ← página actual (0-indexed)
 * }
 */
@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
@Tag(name = "Libros", description = "Gestión del catálogo de libros")
public class LibroController {

    private final LibroService libroService;

    /**
     * GET /api/libros?page=0&size=10&sort=titulo
     *
     * Parámetros de paginación:
     * - page: número de página (default: 0)
     * - size: elementos por página (default: 10)
     * - sort: campo por el que ordenar (default: titulo)
     */
    @GetMapping
    @Operation(summary = "Listar libros con paginación")
    public ResponseEntity<Page<LibroResponseDTO>> listarTodos(
            @Parameter(description = "Número de página (empieza en 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Elementos por página")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenación")
            @RequestParam(defaultValue = "titulo") String sort) {
        return ResponseEntity.ok(libroService.obtenerTodos(page, size, sort));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener libro por ID")
    public ResponseEntity<LibroResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.obtenerPorId(id));
    }

    @GetMapping("/isbn/{isbn}")
    @Operation(summary = "Buscar libro por ISBN")
    public ResponseEntity<LibroResponseDTO> obtenerPorIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(libroService.obtenerPorIsbn(isbn));
    }

    /**
     * Búsqueda de texto libre: busca en título, descripción y autor.
     * GET /api/libros/buscar?q=java&page=0&size=5
     */
    @GetMapping("/buscar")
    @Operation(summary = "Búsqueda de libros por texto libre")
    public ResponseEntity<Page<LibroResponseDTO>> buscar(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(libroService.buscarGeneral(q, page, size));
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Listar libros disponibles para préstamo")
    public ResponseEntity<List<LibroResponseDTO>> disponibles() {
        return ResponseEntity.ok(libroService.obtenerDisponibles());
    }

    @GetMapping("/categoria/{categoriaId}")
    @Operation(summary = "Libros por categoría (paginado)")
    public ResponseEntity<Page<LibroResponseDTO>> porCategoria(
            @PathVariable Long categoriaId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(libroService.obtenerPorCategoria(categoriaId, page, size));
    }

    @GetMapping("/autor/{autorId}")
    @Operation(summary = "Libros por autor (paginado)")
    public ResponseEntity<Page<LibroResponseDTO>> porAutor(
            @PathVariable Long autorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(libroService.obtenerPorAutor(autorId, page, size));
    }

    /**
     * Estadísticas: libros agrupados por categoría.
     * GET /api/libros/estadisticas/por-categoria
     * Respuesta: {"Ficción": 45, "Ciencia": 12, "Historia": 28}
     */
    @GetMapping("/estadisticas/por-categoria")
    @Operation(summary = "Estadísticas: cantidad de libros por categoría")
    public ResponseEntity<Map<String, Long>> estadisticasPorCategoria() {
        return ResponseEntity.ok(libroService.estadisticasPorCategoria());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Crear libro", description = "Solo administradores")
    public ResponseEntity<LibroResponseDTO> crear(@Valid @RequestBody LibroRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Actualizar libro", description = "Solo administradores")
    public ResponseEntity<LibroResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody LibroRequestDTO dto) {
        return ResponseEntity.ok(libroService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Eliminar libro", description = "Solo administradores")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}

package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.dto.request.AutorRequestDTO;
import com.ejemplo.biblioteca.dto.response.AutorResponseDTO;
import com.ejemplo.biblioteca.entity.Autor;
import com.ejemplo.biblioteca.exception.BusinessException;
import com.ejemplo.biblioteca.exception.ResourceNotFoundException;
import com.ejemplo.biblioteca.repository.AutorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          SERVICIO: AUTOR                                    ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * @Service → Marca esta clase como un componente de servicio.
 *   Es un @Component especializado para la capa de lógica de negocio.
 *   Spring lo detecta y crea un Bean singleton.
 *
 * La capa de servicio es donde vive la LÓGICA DE NEGOCIO:
 * - Validaciones de negocio (ej: ¿puede prestarse este libro?)
 * - Coordinación entre múltiples repositorios
 * - Transformaciones de datos (Entity ↔ DTO)
 * - Transacciones
 *
 * @Transactional → Muy importante. Define el comportamiento transaccional:
 *   - Si el método completa sin excepciones → COMMIT (guardar cambios)
 *   - Si lanza una RuntimeException → ROLLBACK (deshacer todo)
 *   - Garantiza consistencia de datos (ACID)
 *
 *   readOnly = true → optimización para lecturas:
 *   - Hibernate no hace "dirty checking" (no busca cambios)
 *   - La BD puede usar réplicas de solo lectura
 *
 * Principio de separación: el servicio NO sabe de HTTP.
 * Solo conoce entidades, repositorios y excepciones de negocio.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AutorService {

    private final AutorRepository autorRepository;

    // ──────────────────────────────────────────────────────
    // OPERACIONES DE LECTURA (readOnly = true heredado de clase)
    // ──────────────────────────────────────────────────────

    public List<AutorResponseDTO> obtenerTodos() {
        log.debug("Obteniendo todos los autores");
        return autorRepository.findAll()
                .stream()
                .map(this::mapearAResponseDTO)
                // .collect(Collectors.toList()) equivale a .toList() en Java 16+
                .toList();
    }

    public AutorResponseDTO obtenerPorId(Long id) {
        Autor autor = autorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Autor", "id", id));
        return mapearAResponseDTO(autor);
    }

    public List<AutorResponseDTO> buscarPorTexto(String texto) {
        return autorRepository.buscarPorTexto(texto)
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    public List<AutorResponseDTO> obtenerPorNacionalidad(String nacionalidad) {
        return autorRepository.findByNacionalidadIgnoreCase(nacionalidad)
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    public List<AutorResponseDTO> obtenerAutoresConLibros() {
        return autorRepository.findAutoresConLibros()
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    // ──────────────────────────────────────────────────────
    // OPERACIONES DE ESCRITURA (sobreescriben readOnly = false)
    // ──────────────────────────────────────────────────────

    @Transactional
    public AutorResponseDTO crear(AutorRequestDTO dto) {
        log.info("Creando autor: {} {}", dto.getNombre(), dto.getApellido());

        // Validación de negocio: no duplicados
        if (autorRepository.existsByNombreAndApellido(dto.getNombre(), dto.getApellido())) {
            throw new BusinessException(
                    String.format("Ya existe un autor con el nombre '%s %s'",
                            dto.getNombre(), dto.getApellido())
            );
        }

        // Mapear DTO → Entidad
        Autor autor = Autor.builder()
                .nombre(dto.getNombre())
                .apellido(dto.getApellido())
                .nacionalidad(dto.getNacionalidad())
                .biografia(dto.getBiografia())
                .build();

        // Guardar en BD (save() devuelve la entidad con el ID generado)
        Autor autorGuardado = autorRepository.save(autor);
        log.info("Autor creado con ID: {}", autorGuardado.getId());

        return mapearAResponseDTO(autorGuardado);
    }

    @Transactional
    public AutorResponseDTO actualizar(Long id, AutorRequestDTO dto) {
        log.info("Actualizando autor ID: {}", id);

        Autor autor = autorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Autor", "id", id));

        // Verificar duplicado (excluyendo el mismo autor)
        autorRepository.findByNombreAndApellido(dto.getNombre(), dto.getApellido())
                .filter(a -> !a.getId().equals(id))
                .ifPresent(a -> {
                    throw new BusinessException(
                            String.format("Ya existe otro autor con el nombre '%s %s'",
                                    dto.getNombre(), dto.getApellido()));
                });

        // Actualizar campos
        autor.setNombre(dto.getNombre());
        autor.setApellido(dto.getApellido());
        autor.setNacionalidad(dto.getNacionalidad());
        autor.setBiografia(dto.getBiografia());

        /**
         * No necesitamos llamar a save() explícitamente.
         * Como estamos en una transacción (@Transactional),
         * Hibernate detecta los cambios y hace UPDATE automático al finalizar.
         * Esto se llama "dirty checking".
         *
         * Pero llamar a save() también funciona y es más explícito.
         */
        Autor autorActualizado = autorRepository.save(autor);
        return mapearAResponseDTO(autorActualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        log.info("Eliminando autor ID: {}", id);

        Autor autor = autorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Autor", "id", id));

        if (!autor.getLibros().isEmpty()) {
            throw new BusinessException(
                    "No se puede eliminar el autor porque tiene " +
                    autor.getLibros().size() + " libro(s) asociado(s). " +
                    "Elimina primero los libros."
            );
        }

        autorRepository.delete(autor);
        log.info("Autor eliminado: {} {}", autor.getNombre(), autor.getApellido());
    }

    // ──────────────────────────────────────────────────────
    // MAPEO: Entidad → DTO
    // ──────────────────────────────────────────────────────

    /**
     * Método de mapeo: convierte la entidad Autor a AutorResponseDTO.
     *
     * En proyectos reales se usa MapStruct (procesador de anotaciones)
     * que genera estos métodos automáticamente en tiempo de compilación.
     * Aquí lo hacemos manual para que se vea el proceso.
     */
    private AutorResponseDTO mapearAResponseDTO(Autor autor) {
        return AutorResponseDTO.builder()
                .id(autor.getId())
                .nombre(autor.getNombre())
                .apellido(autor.getApellido())
                .nacionalidad(autor.getNacionalidad())
                .biografia(autor.getBiografia())
                .cantidadLibros(autor.getLibros().size())
                .build();
    }

}

package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.dto.request.LibroRequestDTO;
import com.ejemplo.biblioteca.dto.response.LibroResponseDTO;
import com.ejemplo.biblioteca.entity.Autor;
import com.ejemplo.biblioteca.entity.Categoria;
import com.ejemplo.biblioteca.entity.Libro;
import com.ejemplo.biblioteca.exception.BusinessException;
import com.ejemplo.biblioteca.exception.ResourceNotFoundException;
import com.ejemplo.biblioteca.repository.AutorRepository;
import com.ejemplo.biblioteca.repository.CategoriaRepository;
import com.ejemplo.biblioteca.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          SERVICIO: LIBRO                                    ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Demuestra características avanzadas:
 * - Paginación con Pageable
 * - Búsqueda con múltiples criterios
 * - Estadísticas con consultas agregadas
 * - Coordinación de múltiples repositorios
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final CategoriaRepository categoriaRepository;

    // ──────────────────────────────────────────────────────
    // LECTURAS CON PAGINACIÓN
    // ──────────────────────────────────────────────────────

    /**
     * Obtiene todos los libros con paginación.
     *
     * Page<T> es el objeto de paginación de Spring Data.
     * Contiene: contenido, total de páginas, total de elementos, etc.
     *
     * @param pagina  número de página (empezando en 0)
     * @param tamanio elementos por página
     * @param ordenarPor campo por el que ordenar
     */
    public Page<LibroResponseDTO> obtenerTodos(int pagina, int tamanio, String ordenarPor) {
        /**
         * PageRequest.of() crea un Pageable:
         * - página 0 = primera página
         * - tamanio = elementos por página
         * - Sort.by = columna y dirección
         */
        Pageable pageable = PageRequest.of(
                pagina,
                tamanio,
                Sort.by(Sort.Direction.ASC, ordenarPor)
        );

        // Page.map() transforma cada elemento del Page manteniendo la paginación
        return libroRepository.findAll(pageable)
                .map(this::mapearAResponseDTO);
    }

    public LibroResponseDTO obtenerPorId(Long id) {
        Libro libro = libroRepository.findByIdWithAutor(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro", "id", id));
        return mapearAResponseDTO(libro);
    }

    public LibroResponseDTO obtenerPorIsbn(String isbn) {
        Libro libro = libroRepository.findByIsbn(isbn)
                .orElseThrow(() -> new ResourceNotFoundException("Libro", "ISBN", isbn));
        return mapearAResponseDTO(libro);
    }

    public Page<LibroResponseDTO> buscarPorTitulo(String titulo, int pagina, int tamanio) {
        Pageable pageable = PageRequest.of(pagina, tamanio, Sort.by("titulo"));
        return libroRepository.findByTituloContainingIgnoreCase(titulo, pageable)
                .map(this::mapearAResponseDTO);
    }

    public Page<LibroResponseDTO> buscarGeneral(String texto, int pagina, int tamanio) {
        Pageable pageable = PageRequest.of(pagina, tamanio, Sort.by("titulo"));
        return libroRepository.buscarPorTexto(texto, pageable)
                .map(this::mapearAResponseDTO);
    }

    public Page<LibroResponseDTO> obtenerPorCategoria(Long categoriaId, int pagina, int tamanio) {
        Pageable pageable = PageRequest.of(pagina, tamanio, Sort.by("titulo"));
        return libroRepository.findByCategoriaId(categoriaId, pageable)
                .map(this::mapearAResponseDTO);
    }

    public Page<LibroResponseDTO> obtenerPorAutor(Long autorId, int pagina, int tamanio) {
        Pageable pageable = PageRequest.of(pagina, tamanio, Sort.by("titulo"));
        return libroRepository.findByAutorId(autorId, pageable)
                .map(this::mapearAResponseDTO);
    }

    public List<LibroResponseDTO> obtenerDisponibles() {
        return libroRepository.findByStockDisponibleGreaterThan(0)
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    /**
     * Estadísticas: libros por categoría.
     * Devuelve un mapa {nombreCategoria: cantidad}
     */
    public Map<String, Long> estadisticasPorCategoria() {
        return libroRepository.contarLibrosPorCategoria()
                .stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],   // nombre de la categoría
                        row -> (Long) row[1]       // cantidad de libros
                ));
    }

    // ──────────────────────────────────────────────────────
    // ESCRITURA
    // ──────────────────────────────────────────────────────

    @Transactional
    public LibroResponseDTO crear(LibroRequestDTO dto) {
        log.info("Creando libro: {}", dto.getTitulo());

        if (libroRepository.existsByIsbn(dto.getIsbn())) {
            throw new BusinessException("Ya existe un libro con el ISBN: " + dto.getIsbn());
        }

        Autor autor = autorRepository.findById(dto.getAutorId())
                .orElseThrow(() -> new ResourceNotFoundException("Autor", "id", dto.getAutorId()));

        Categoria categoria = null;
        if (dto.getCategoriaId() != null) {
            categoria = categoriaRepository.findById(dto.getCategoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría", "id", dto.getCategoriaId()));
        }

        int stock = dto.getStockTotal() != null ? dto.getStockTotal() : 1;

        Libro libro = Libro.builder()
                .titulo(dto.getTitulo())
                .isbn(dto.getIsbn())
                .anioPublicacion(dto.getAnioPublicacion())
                .descripcion(dto.getDescripcion())
                .precio(dto.getPrecio())
                .stockTotal(stock)
                .stockDisponible(stock)
                .imagenPortada(dto.getImagenPortada())
                .autor(autor)
                .categoria(categoria)
                .build();

        Libro libroGuardado = libroRepository.save(libro);
        log.info("Libro creado con ID: {}", libroGuardado.getId());
        return mapearAResponseDTO(libroGuardado);
    }

    @Transactional
    public LibroResponseDTO actualizar(Long id, LibroRequestDTO dto) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro", "id", id));

        libroRepository.findByIsbn(dto.getIsbn())
                .filter(l -> !l.getId().equals(id))
                .ifPresent(l -> {
                    throw new BusinessException("Ya existe otro libro con el ISBN: " + dto.getIsbn());
                });

        Autor autor = autorRepository.findById(dto.getAutorId())
                .orElseThrow(() -> new ResourceNotFoundException("Autor", "id", dto.getAutorId()));

        Categoria categoria = null;
        if (dto.getCategoriaId() != null) {
            categoria = categoriaRepository.findById(dto.getCategoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría", "id", dto.getCategoriaId()));
        }

        libro.setTitulo(dto.getTitulo());
        libro.setIsbn(dto.getIsbn());
        libro.setAnioPublicacion(dto.getAnioPublicacion());
        libro.setDescripcion(dto.getDescripcion());
        libro.setPrecio(dto.getPrecio());
        libro.setImagenPortada(dto.getImagenPortada());
        libro.setAutor(autor);
        libro.setCategoria(categoria);

        if (dto.getStockTotal() != null) {
            int diferencia = dto.getStockTotal() - libro.getStockTotal();
            libro.setStockTotal(dto.getStockTotal());
            libro.setStockDisponible(Math.max(0, libro.getStockDisponible() + diferencia));
        }

        return mapearAResponseDTO(libroRepository.save(libro));
    }

    @Transactional
    public void eliminar(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro", "id", id));

        if (libro.getStockDisponible() < libro.getStockTotal()) {
            throw new BusinessException(
                    "No se puede eliminar el libro porque tiene ejemplares prestados actualmente."
            );
        }

        libroRepository.delete(libro);
        log.info("Libro eliminado: {}", libro.getTitulo());
    }

    // ──────────────────────────────────────────────────────
    // MAPEO
    // ──────────────────────────────────────────────────────

    private LibroResponseDTO mapearAResponseDTO(Libro libro) {
        LibroResponseDTO.LibroResponseDTOBuilder builder = LibroResponseDTO.builder()
                .id(libro.getId())
                .titulo(libro.getTitulo())
                .isbn(libro.getIsbn())
                .anioPublicacion(libro.getAnioPublicacion())
                .descripcion(libro.getDescripcion())
                .precio(libro.getPrecio())
                .stockTotal(libro.getStockTotal())
                .stockDisponible(libro.getStockDisponible())
                .disponible(libro.estaDisponible())
                .imagenPortada(libro.getImagenPortada())
                .fechaCreacion(libro.getFechaCreacion());

        if (libro.getAutor() != null) {
            builder.autorId(libro.getAutor().getId())
                   .autorNombre(libro.getAutor().getNombre())
                   .autorApellido(libro.getAutor().getApellido());
        }

        if (libro.getCategoria() != null) {
            builder.categoriaId(libro.getCategoria().getId())
                   .categoriaNombre(libro.getCategoria().getNombre());
        }

        return builder.build();
    }

}

package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.dto.request.PrestamoRequestDTO;
import com.ejemplo.biblioteca.dto.response.PrestamoResponseDTO;
import com.ejemplo.biblioteca.entity.Libro;
import com.ejemplo.biblioteca.entity.Prestamo;
import com.ejemplo.biblioteca.entity.Usuario;
import com.ejemplo.biblioteca.entity.enums.EstadoPrestamo;
import com.ejemplo.biblioteca.exception.BusinessException;
import com.ejemplo.biblioteca.exception.ResourceNotFoundException;
import com.ejemplo.biblioteca.repository.LibroRepository;
import com.ejemplo.biblioteca.repository.PrestamoRepository;
import com.ejemplo.biblioteca.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          SERVICIO: PRÉSTAMO                                  ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Gestiona el ciclo de vida de los préstamos:
 * 1. Crear préstamo (verificar disponibilidad, límites)
 * 2. Devolver libro
 * 3. Marcar vencidos
 * 4. Consultar historial
 *
 * Demuestra cómo obtener el usuario autenticado desde el SecurityContext.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;
    private final UsuarioRepository usuarioRepository;

    // Límite máximo de préstamos activos por usuario
    private static final int MAX_PRESTAMOS_ACTIVOS = 3;

    // ──────────────────────────────────────────────────────
    // LECTURAS
    // ──────────────────────────────────────────────────────

    public List<PrestamoResponseDTO> obtenerTodos() {
        return prestamoRepository.findAll()
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    public PrestamoResponseDTO obtenerPorId(Long id) {
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo", "id", id));
        return mapearAResponseDTO(prestamo);
    }

    public List<PrestamoResponseDTO> obtenerMisPrestamos() {
        Long usuarioId = obtenerUsuarioAutenticadoId();
        return prestamoRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    public List<PrestamoResponseDTO> obtenerPrestamosPorUsuario(Long usuarioId) {
        return prestamoRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    public List<PrestamoResponseDTO> obtenerVencidos() {
        return prestamoRepository.findPrestamosVencidos(LocalDate.now())
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    // ──────────────────────────────────────────────────────
    // ESCRITURA: CREAR PRÉSTAMO
    // ──────────────────────────────────────────────────────

    @Transactional
    public PrestamoResponseDTO crearPrestamo(PrestamoRequestDTO dto) {
        Long usuarioId = obtenerUsuarioAutenticadoId();
        log.info("Usuario {} solicitando préstamo del libro {}", usuarioId, dto.getLibroId());

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", usuarioId));

        Libro libro = libroRepository.findById(dto.getLibroId())
                .orElseThrow(() -> new ResourceNotFoundException("Libro", "id", dto.getLibroId()));

        // ── REGLAS DE NEGOCIO ────────────────────────────────

        // 1. El libro debe estar disponible
        if (!libro.estaDisponible()) {
            throw new BusinessException(
                    "El libro '" + libro.getTitulo() + "' no tiene ejemplares disponibles."
            );
        }

        // 2. El usuario no puede tener ya ese libro prestado
        if (prestamoRepository.existsByUsuarioIdAndLibroIdAndEstado(
                usuarioId, dto.getLibroId(), EstadoPrestamo.ACTIVO)) {
            throw new BusinessException("Ya tienes este libro prestado actualmente.");
        }

        // 3. Límite de préstamos activos
        long prestamosActivos = prestamoRepository.countByUsuarioIdAndEstado(
                usuarioId, EstadoPrestamo.ACTIVO);
        if (prestamosActivos >= MAX_PRESTAMOS_ACTIVOS) {
            throw new BusinessException(
                    String.format("Has alcanzado el límite de %d préstamos activos simultáneos.",
                            MAX_PRESTAMOS_ACTIVOS)
            );
        }

        // 4. La fecha límite debe ser máximo 30 días en el futuro
        LocalDate maxFecha = LocalDate.now().plusDays(30);
        if (dto.getFechaLimiteDevolucion().isAfter(maxFecha)) {
            throw new BusinessException("La fecha límite no puede superar 30 días desde hoy.");
        }

        // ── CREAR EL PRÉSTAMO ─────────────────────────────────

        // Reducir el stock del libro
        libro.prestar();
        libroRepository.save(libro);

        Prestamo prestamo = Prestamo.builder()
                .usuario(usuario)
                .libro(libro)
                .fechaLimiteDevolucion(dto.getFechaLimiteDevolucion())
                .observaciones(dto.getObservaciones())
                .estado(EstadoPrestamo.ACTIVO)
                .build();

        Prestamo prestamoGuardado = prestamoRepository.save(prestamo);
        log.info("Préstamo creado: ID={}, Libro='{}', Usuario='{}'",
                prestamoGuardado.getId(), libro.getTitulo(), usuario.getEmail());

        return mapearAResponseDTO(prestamoGuardado);
    }

    // ──────────────────────────────────────────────────────
    // ESCRITURA: DEVOLVER LIBRO
    // ──────────────────────────────────────────────────────

    @Transactional
    public PrestamoResponseDTO devolverLibro(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo", "id", prestamoId));

        if (prestamo.getEstado() == EstadoPrestamo.DEVUELTO) {
            throw new BusinessException("Este préstamo ya fue devuelto.");
        }

        // Registrar la devolución
        prestamo.registrarDevolucion();
        prestamoRepository.save(prestamo);

        // Aumentar el stock del libro
        Libro libro = prestamo.getLibro();
        libro.devolver();
        libroRepository.save(libro);

        log.info("Libro devuelto: Préstamo ID={}, Libro='{}'",
                prestamoId, libro.getTitulo());

        return mapearAResponseDTO(prestamo);
    }

    // ──────────────────────────────────────────────────────
    // PROCESO: MARCAR VENCIDOS (podría ejecutarse como tarea programada)
    // ──────────────────────────────────────────────────────

    @Transactional
    public int marcarPrestamosVencidos() {
        List<Prestamo> vencidos = prestamoRepository.findPrestamosVencidos(LocalDate.now());
        vencidos.forEach(p -> p.setEstado(EstadoPrestamo.VENCIDO));
        prestamoRepository.saveAll(vencidos);
        log.info("Marcados {} préstamos como vencidos", vencidos.size());
        return vencidos.size();
    }

    // ──────────────────────────────────────────────────────
    // UTILIDADES
    // ──────────────────────────────────────────────────────

    /**
     * Obtiene el ID del usuario actualmente autenticado
     * desde el SecurityContextHolder.
     *
     * El SecurityContext es un almacén ThreadLocal.
     * Nuestro JwtAuthFilter ya colocó la autenticación ahí.
     */
    private Long obtenerUsuarioAutenticadoId() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario autenticado", "email", userDetails.getUsername()))
                .getId();
    }

    private PrestamoResponseDTO mapearAResponseDTO(Prestamo prestamo) {
        return PrestamoResponseDTO.builder()
                .id(prestamo.getId())
                .usuarioId(prestamo.getUsuario().getId())
                .usuarioNombre(prestamo.getUsuario().getNombreCompleto())
                .usuarioEmail(prestamo.getUsuario().getEmail())
                .libroId(prestamo.getLibro().getId())
                .libroTitulo(prestamo.getLibro().getTitulo())
                .libroIsbn(prestamo.getLibro().getIsbn())
                .fechaPrestamo(prestamo.getFechaPrestamo())
                .fechaLimiteDevolucion(prestamo.getFechaLimiteDevolucion())
                .fechaDevolucionReal(prestamo.getFechaDevolucionReal())
                .estado(prestamo.getEstado())
                .observaciones(prestamo.getObservaciones())
                .vencido(prestamo.estaVencido())
                .build();
    }

}

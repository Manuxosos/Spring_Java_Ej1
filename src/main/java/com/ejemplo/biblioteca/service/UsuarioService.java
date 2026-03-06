package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.dto.request.UsuarioRequestDTO;
import com.ejemplo.biblioteca.dto.response.UsuarioResponseDTO;
import com.ejemplo.biblioteca.entity.Usuario;
import com.ejemplo.biblioteca.entity.enums.EstadoPrestamo;
import com.ejemplo.biblioteca.entity.enums.Rol;
import com.ejemplo.biblioteca.exception.BusinessException;
import com.ejemplo.biblioteca.exception.ResourceNotFoundException;
import com.ejemplo.biblioteca.repository.PrestamoRepository;
import com.ejemplo.biblioteca.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          SERVICIO: USUARIO                                  ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Gestión de usuarios del sistema.
 * También usado por el AuthService para el registro.
 *
 * Inyecta PasswordEncoder para hashear contraseñas con BCrypt.
 * La contraseña NUNCA se guarda en texto plano.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PrestamoRepository prestamoRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponseDTO> obtenerTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    public UsuarioResponseDTO obtenerPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        return mapearAResponseDTO(usuario);
    }

    public List<UsuarioResponseDTO> buscarUsuarios(String texto) {
        return usuarioRepository.findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(texto, texto)
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    @Transactional
    public UsuarioResponseDTO registrar(UsuarioRequestDTO dto) {
        log.info("Registrando nuevo usuario: {}", dto.getEmail());

        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Ya existe un usuario con el email: " + dto.getEmail());
        }

        Usuario usuario = Usuario.builder()
                .nombre(dto.getNombre())
                .apellido(dto.getApellido())
                .email(dto.getEmail())
                /**
                 * passwordEncoder.encode() convierte "MiPassword1" en
                 * "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZ..."
                 *
                 * BCrypt es unidireccional: no puedes "desencriptar".
                 * Para verificar: passwordEncoder.matches(rawPassword, encodedPassword)
                 */
                .password(passwordEncoder.encode(dto.getPassword()))
                .rol(Rol.ROLE_USUARIO) // Por defecto todos son USUARIO
                .activo(true)
                .build();

        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        log.info("Usuario registrado con ID: {}", usuarioGuardado.getId());
        return mapearAResponseDTO(usuarioGuardado);
    }

    @Transactional
    public UsuarioResponseDTO darRolAdmin(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        usuario.setRol(Rol.ROLE_ADMIN);
        return mapearAResponseDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public void desactivar(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        long prestamosActivos = prestamoRepository.countByUsuarioIdAndEstado(id, EstadoPrestamo.ACTIVO);
        if (prestamosActivos > 0) {
            throw new BusinessException(
                    "No se puede desactivar el usuario porque tiene " +
                    prestamosActivos + " préstamo(s) activo(s)."
            );
        }

        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    private UsuarioResponseDTO mapearAResponseDTO(Usuario usuario) {
        long prestamosActivos = prestamoRepository
                .countByUsuarioIdAndEstado(usuario.getId(), EstadoPrestamo.ACTIVO);

        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .email(usuario.getEmail())
                .rol(usuario.getRol())
                .activo(usuario.getActivo())
                .fechaRegistro(usuario.getFechaRegistro())
                .prestamosActivos((int) prestamosActivos)
                .build();
    }

}

package com.ejemplo.biblioteca.security;

import com.ejemplo.biblioteca.entity.Usuario;
import com.ejemplo.biblioteca.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║       IMPLEMENTACIÓN DE UserDetailsService                  ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Spring Security necesita saber cómo cargar los datos del usuario
 * para autenticar. Implementamos esta interfaz para conectar
 * Spring Security con nuestra BD de usuarios.
 *
 * Spring Security llama a loadUserByUsername() durante el login
 * pasando el email del usuario. Nosotros buscamos en la BD
 * y devolvemos un UserDetails con la info de seguridad.
 *
 * UserDetails contiene:
 * - username (email en nuestro caso)
 * - password (hasheada)
 * - authorities (roles)
 * - account enabled/locked/expired flags
 *
 * @RequiredArgsConstructor → Lombok genera constructor con todos los
 *   campos final. Equivale a @Autowired en el constructor.
 *   Es la forma preferida de inyección de dependencias.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    /**
     * Inyección de dependencias por constructor (preferida sobre @Autowired en campo).
     * Spring inyecta automáticamente el repositorio.
     *
     * ¿Por qué constructor injection?
     * - Los campos pueden ser final (inmutables)
     * - Facilita las pruebas unitarias (puedes pasar mocks fácilmente)
     * - Hace explícitas las dependencias
     */
    private final UsuarioRepository usuarioRepository;

    /**
     * Spring Security llama a este método durante la autenticación.
     *
     * Buscamos el usuario por email (en nuestro app el username es el email).
     * Si no existe, lanzamos UsernameNotFoundException → Spring devuelve 401.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Cargando usuario para autenticación: {}", email);

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Usuario no encontrado: {}", email);
                    return new UsernameNotFoundException("Usuario no encontrado con email: " + email);
                });

        if (!usuario.getActivo()) {
            log.warn("Intento de login de usuario inactivo: {}", email);
            throw new UsernameNotFoundException("El usuario está desactivado");
        }

        /**
         * GrantedAuthority → representa un permiso/rol en Spring Security.
         * SimpleGrantedAuthority → implementación simple.
         *
         * Spring Security compara "ROLE_ADMIN" con hasRole("ADMIN")
         * o hasAuthority("ROLE_ADMIN").
         */
        List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority(usuario.getRol().name())
        );

        // User es la implementación por defecto de UserDetails de Spring Security
        return new User(
                usuario.getEmail(),
                usuario.getPassword(),
                usuario.getActivo(),  // enabled
                true,                  // accountNonExpired
                true,                  // credentialsNonExpired
                true,                  // accountNonLocked
                authorities
        );
    }

}

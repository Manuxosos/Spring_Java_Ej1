package com.ejemplo.biblioteca.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          FILTRO DE AUTENTICACIÓN JWT                        ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Spring Security usa una cadena de filtros (Filter Chain).
 * Cada petición HTTP pasa por todos los filtros en orden.
 *
 * Este filtro intercepta CADA petición y:
 * 1. Lee el header "Authorization: Bearer <token>"
 * 2. Extrae y valida el token JWT
 * 3. Si es válido, carga el usuario y lo autentica en el SecurityContext
 * 4. Si no, deja pasar (otros filtros decidirán si requieren auth)
 *
 * OncePerRequestFilter → garantiza que el filtro se ejecuta
 *   exactamente UNA VEZ por petición (evita duplicados en forwards/includes)
 *
 * Cadena de filtros simplificada:
 *   Request → [JwtAuthFilter] → [SecurityFilter] → [Controller]
 *                    ↓
 *             Verifica JWT
 *                    ↓
 *             Autentica usuario en SecurityContext
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // 1. Leer el header de autorización
        final String authHeader = request.getHeader("Authorization");

        // Si no hay header o no empieza con "Bearer ", ignorar y continuar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extraer el token (quitar el prefijo "Bearer ")
        final String jwt = authHeader.substring(7);
        String email;

        try {
            email = jwtUtil.extraerEmail(jwt);
        } catch (Exception ex) {
            log.warn("JWT inválido: {}", ex.getMessage());
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Si tenemos email y el usuario NO está ya autenticado
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            // 4. Validar el token contra el usuario
            if (jwtUtil.esTokenValido(jwt, userDetails)) {

                /**
                 * Crear el objeto de autenticación.
                 *
                 * UsernamePasswordAuthenticationToken:
                 * - principal: quién es el usuario (UserDetails)
                 * - credentials: null (ya no necesitamos la contraseña)
                 * - authorities: qué puede hacer (roles)
                 */
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                /**
                 * 5. Guardar la autenticación en el SecurityContext.
                 *
                 * SecurityContextHolder es el almacén de seguridad de Spring.
                 * Una vez que se establece la autenticación aquí,
                 * Spring Security considera al usuario como AUTENTICADO.
                 *
                 * Es ThreadLocal: cada hilo (petición) tiene su propio contexto.
                 */
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.debug("Usuario autenticado via JWT: {}", email);
            }
        }

        // 6. Continuar con el siguiente filtro de la cadena
        filterChain.doFilter(request, response);
    }

}

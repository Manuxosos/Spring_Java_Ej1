package com.ejemplo.biblioteca.config;

import com.ejemplo.biblioteca.security.JwtAuthenticationFilter;
import com.ejemplo.biblioteca.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          CONFIGURACIÓN DE SPRING SECURITY                   ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * @Configuration → Esta clase define Beans de configuración.
 *   Spring la procesa al arrancar para configurar la app.
 *
 * @EnableWebSecurity → Activa la configuración personalizada de seguridad.
 *   Sin esto, Spring Boot aplica una configuración por defecto
 *   (requiere login para todo, genera contraseña aleatoria).
 *
 * @EnableMethodSecurity → Activa seguridad a nivel de método:
 *   @PreAuthorize("hasRole('ADMIN')") en métodos de Service/Controller.
 *   Más granular que solo configurar las URLs.
 *
 * @Bean → Los métodos con @Bean crean objetos que Spring gestiona (Beans).
 *   Estos objetos se pueden inyectar con @Autowired o constructor injection.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsServiceImpl userDetailsService;

    /**
     * ─────────────────────────────────────────────────────────
     *  BEAN: SecurityFilterChain
     * ─────────────────────────────────────────────────────────
     *
     * Define las reglas de seguridad: qué URLs requieren auth,
     * cómo se gestiona la sesión, qué filtros se usan, etc.
     *
     * @Bean → Spring lo registra y usa automáticamente como
     *         la configuración de seguridad principal.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // ── CSRF ────────────────────────────────────────────
            // Desactivamos CSRF porque usamos JWT (stateless).
            // CSRF es necesario con sesiones/cookies, no con tokens.
            .csrf(AbstractHttpConfigurer::disable)

            // ── AUTORIZACIÓN DE ENDPOINTS ────────────────────────
            .authorizeHttpRequests(auth -> auth

                // Endpoints PÚBLICOS (no requieren token)
                .requestMatchers("/api/auth/**").permitAll()          // Login y registro
                .requestMatchers("/swagger-ui/**").permitAll()        // Documentación
                .requestMatchers("/swagger-ui.html").permitAll()
                .requestMatchers("/api-docs/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()        // Consola H2
                .requestMatchers("/actuator/health").permitAll()      // Health check

                // GET públicos: ver libros, autores y categorías sin login
                .requestMatchers(HttpMethod.GET, "/api/libros/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/autores/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/categorias/**").permitAll()

                // Solo ADMIN puede crear/editar/eliminar libros, autores, categorías
                .requestMatchers(HttpMethod.POST, "/api/libros/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/libros/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/libros/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/autores/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/autores/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/autores/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/categorias/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/categorias/**").hasRole("ADMIN")

                // Gestión de usuarios: solo ADMIN
                .requestMatchers("/api/usuarios/**").hasRole("ADMIN")

                // TODO lo demás requiere estar autenticado
                .anyRequest().authenticated()
            )

            // ── GESTIÓN DE SESIÓN ────────────────────────────────
            // STATELESS: Spring NO crea sesiones HTTP.
            // Cada petición se autentica con el JWT independientemente.
            // Esto hace la app escalable (varios servidores sin sesiones compartidas).
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // ── PROVEEDOR DE AUTENTICACIÓN ───────────────────────
            .authenticationProvider(authenticationProvider())

            // ── AÑADIR NUESTRO FILTRO JWT ────────────────────────
            // Añadimos nuestro filtro ANTES del filtro de usuario/contraseña.
            // Así autenticamos via JWT antes de que Spring intente otro método.
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

            // ── CONSOLA H2 ───────────────────────────────────────
            // H2 Console usa frames HTML, necesitamos desactivar X-Frame-Options
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    /**
     * ─────────────────────────────────────────────────────────
     *  BEAN: PasswordEncoder
     * ─────────────────────────────────────────────────────────
     *
     * BCrypt es el algoritmo estándar para hashear contraseñas.
     * Es adaptativo: el "strength" (factor de trabajo) se puede aumentar.
     *
     * NUNCA guardes contraseñas en texto plano.
     * BCrypt genera hashes diferentes para el mismo password:
     *   "password123" → "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p..." (diferente cada vez)
     *   Pero matches() siempre verifica correctamente.
     *
     * strength = 10 es el valor por defecto (balance seguridad/velocidad).
     * Valores más altos son más seguros pero más lentos (2^strength iteraciones).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    /**
     * ─────────────────────────────────────────────────────────
     *  BEAN: AuthenticationProvider
     * ─────────────────────────────────────────────────────────
     *
     * DaoAuthenticationProvider coordina:
     * - UserDetailsService: cómo cargar el usuario de la BD
     * - PasswordEncoder: cómo comparar contraseñas
     *
     * Spring llama a esto durante el login para verificar
     * que la contraseña ingresada coincide con el hash guardado.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * ─────────────────────────────────────────────────────────
     *  BEAN: AuthenticationManager
     * ─────────────────────────────────────────────────────────
     *
     * El AuthenticationManager es el orquestador de la autenticación.
     * Lo necesitamos en el AuthController para autenticar manualmente
     * al hacer login: authManager.authenticate(credentials)
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}

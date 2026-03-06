package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.dto.request.LoginRequestDTO;
import com.ejemplo.biblioteca.dto.request.UsuarioRequestDTO;
import com.ejemplo.biblioteca.dto.response.LoginResponseDTO;
import com.ejemplo.biblioteca.dto.response.UsuarioResponseDTO;
import com.ejemplo.biblioteca.entity.Usuario;
import com.ejemplo.biblioteca.repository.UsuarioRepository;
import com.ejemplo.biblioteca.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          SERVICIO DE AUTENTICACIÓN                          ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Gestiona el login y registro de usuarios.
 * Genera tokens JWT al autenticarse correctamente.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    /**
     * Registra un nuevo usuario y devuelve el token JWT.
     */
    @Transactional
    public LoginResponseDTO registrar(UsuarioRequestDTO dto) {
        // Crear el usuario
        usuarioService.registrar(dto);

        // Hacer login automático y devolver token
        LoginRequestDTO loginDTO = new LoginRequestDTO();
        loginDTO.setEmail(dto.getEmail());
        loginDTO.setPassword(dto.getPassword());
        return login(loginDTO);
    }

    /**
     * Autentica al usuario y devuelve un token JWT.
     *
     * Flujo:
     * 1. authenticationManager.authenticate() verifica email + password
     *    → Internamente usa UserDetailsServiceImpl y BCryptPasswordEncoder
     *    → Si son incorrectos: lanza BadCredentialsException → 401
     * 2. Si es correcto: generamos el JWT
     * 3. Devolvemos el token al cliente
     */
    public LoginResponseDTO login(LoginRequestDTO dto) {
        log.info("Intento de login: {}", dto.getEmail());

        /**
         * UsernamePasswordAuthenticationToken:
         * El objeto que le decimos a Spring Security que queremos autenticar.
         * Spring lo pasa al AuthenticationProvider → UserDetailsService → BCrypt.
         */
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
        );

        // Si llegamos aquí, las credenciales son correctas
        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        String token = jwtUtil.generarToken(userDetails);

        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail()).orElseThrow();

        log.info("Login exitoso: {}", dto.getEmail());

        return LoginResponseDTO.builder()
                .token(token)
                .tipo("Bearer")
                .usuarioId(usuario.getId())
                .email(usuario.getEmail())
                .nombre(usuario.getNombreCompleto())
                .rol(usuario.getRol())
                .expiracion(jwtUtil.extraerExpiracion(token).getTime())
                .build();
    }

}

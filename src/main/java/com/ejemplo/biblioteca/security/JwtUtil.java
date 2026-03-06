package com.ejemplo.biblioteca.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          JWT UTILITY - Gestión de Tokens                    ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * ¿Qué es un JWT (JSON Web Token)?
 *
 * Es una cadena codificada en Base64 con tres partes separadas por puntos:
 *
 *   HEADER.PAYLOAD.SIGNATURE
 *
 *   HEADER: {"alg":"HS256","typ":"JWT"}
 *   → Algoritmo de firma y tipo de token
 *
 *   PAYLOAD: {"sub":"user@email.com","rol":"ROLE_ADMIN","iat":...,"exp":...}
 *   → Datos del usuario (claims). NO es privado, solo codificado.
 *
 *   SIGNATURE: HMAC-SHA256(base64(header) + "." + base64(payload), secret)
 *   → Firma que verifica que el token no fue modificado.
 *
 * Flujo de autenticación con JWT:
 *   1. POST /api/auth/login {email, password}
 *   2. Servidor verifica credenciales
 *   3. Servidor genera JWT y lo devuelve
 *   4. Cliente guarda el JWT (localStorage, cookie, etc.)
 *   5. Cliente envía en cada petición: Authorization: Bearer <jwt>
 *   6. Servidor valida el JWT en cada petición
 *   7. Si válido: procesa la petición. Si no: 401 Unauthorized.
 *
 * Ventaja sobre sesiones: el servidor NO guarda estado (stateless).
 * Escala horizontalmente (múltiples instancias) sin compartir sesiones.
 *
 * @Component → Spring crea una instancia y la gestiona (Bean singleton).
 * @Value → Inyecta valores del application.properties en campos Java.
 */
@Component
@Slf4j
public class JwtUtil {

    /**
     * @Value("${jwt.secret}") → Inyecta el valor de la propiedad
     * "jwt.secret" del application.properties en esta variable.
     *
     * En producción: usa variables de entorno o un vault de secretos.
     * Nunca hardcodees la clave secreta en el código.
     */
    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long expiracionMs;

    // ──────────────────────────────────────────────────────
    // GENERACIÓN DE TOKENS
    // ──────────────────────────────────────────────────────

    /**
     * Genera un JWT token para el usuario autenticado.
     *
     * Claims (datos del payload):
     * - sub (subject): email del usuario
     * - iat (issued at): cuándo se creó
     * - exp (expiration): cuándo expira
     * - rol: rol del usuario (dato personalizado)
     */
    public String generarToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("rol", userDetails.getAuthorities().stream()
                .findFirst()
                .map(Object::toString)
                .orElse("ROLE_USUARIO"));
        return generarToken(claims, userDetails.getUsername());
    }

    private String generarToken(Map<String, Object> extraClaims, String subject) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(subject)           // email del usuario
                .issuedAt(new Date())        // fecha de creación
                .expiration(new Date(System.currentTimeMillis() + expiracionMs))
                .signWith(getSigningKey())   // firma con nuestra clave secreta
                .compact();                  // genera el String JWT
    }

    // ──────────────────────────────────────────────────────
    // VALIDACIÓN DE TOKENS
    // ──────────────────────────────────────────────────────

    /**
     * Verifica que el token sea válido para el usuario.
     * Comprueba: firma correcta, email coincide, no expirado.
     */
    public boolean esTokenValido(String token, UserDetails userDetails) {
        final String email = extraerEmail(token);
        return email.equals(userDetails.getUsername()) && !estaExpirado(token);
    }

    /**
     * Extrae el email (subject) del token.
     */
    public String extraerEmail(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    public Date extraerExpiracion(String token) {
        return extraerClaim(token, Claims::getExpiration);
    }

    private boolean estaExpirado(String token) {
        return extraerExpiracion(token).before(new Date());
    }

    /**
     * Extrae cualquier claim del token usando una función.
     *
     * Function<Claims, T> → es una función lambda que transforma Claims en T.
     * Ejemplo: Claims::getSubject → extrae el "sub" como String.
     */
    private <T> T extraerClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extraerTodosClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Parsea y valida la firma del JWT.
     * Si la firma es inválida o el token está corrupto, lanza JwtException.
     */
    private Claims extraerTodosClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Convierte la clave secreta (String) a un objeto SecretKey
     * que usa la librería JJWT para firmar.
     *
     * La clave se codifica en Base64 para que sea segura.
     * HS256 requiere al menos 256 bits (32 bytes).
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(
            java.util.Base64.getEncoder().encodeToString(secretKey.getBytes())
        );
        return Keys.hmacShaKeyFor(keyBytes);
    }

}

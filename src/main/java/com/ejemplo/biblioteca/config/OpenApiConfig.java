package com.ejemplo.biblioteca.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          CONFIGURACIÓN DE SWAGGER / OPENAPI 3               ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Swagger UI es una interfaz web que genera automáticamente
 * documentación interactiva de tu API REST.
 *
 * Con Swagger puedes:
 * - Ver todos los endpoints disponibles
 * - Entender qué parámetros acepta cada endpoint
 * - Probar los endpoints directamente desde el navegador
 * - Compartir la documentación con otros equipos
 *
 * URL de acceso: http://localhost:8080/swagger-ui.html
 *
 * @SecurityScheme → Define el esquema de seguridad para Swagger.
 *   Tipo "http" + scheme "bearer" → aparece el botón "Authorize"
 *   donde puedes pegar el JWT token para hacer peticiones protegidas.
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "📚 Biblioteca Digital API",
        version = "1.0.0",
        description = """
            API REST completa para gestión de una biblioteca digital.

            ## Características demostradas
            - ✅ CRUD completo con Spring MVC
            - ✅ Persistencia con JPA/Hibernate + H2
            - ✅ Autenticación JWT con Spring Security
            - ✅ Validación de datos (@Valid)
            - ✅ Paginación y filtrado
            - ✅ Manejo global de errores
            - ✅ Patrón DTO

            ## Cómo usar
            1. Regístrate en `POST /api/auth/registro`
            2. Inicia sesión en `POST /api/auth/login`
            3. Copia el token JWT de la respuesta
            4. Pulsa el botón **Authorize** arriba y pega el token
            5. ¡Ya puedes usar los endpoints protegidos!

            ## Usuarios de prueba pre-cargados
            - **Admin**: admin@biblioteca.com / Admin1234
            - **Usuario**: juan@email.com / Usuario1234
            """,
        contact = @Contact(
            name = "Proyecto Educativo Spring Boot"
        )
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "Servidor de desarrollo")
    }
)
@SecurityScheme(
    name = "Bearer Authentication",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "Introduce el JWT token obtenido en /api/auth/login. Ejemplo: eyJhbGciOiJIUzI1NiJ9..."
)
public class OpenApiConfig {
    // La configuración se hace via anotaciones, no necesita código adicional.
}

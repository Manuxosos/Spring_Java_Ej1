package com.ejemplo.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║           PUNTO DE ENTRADA DE LA APLICACIÓN                ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Esta es la clase principal de Spring Boot.
 * Solo necesitas esta clase (y el pom.xml) para arrancar toda la app.
 *
 * @SpringBootApplication es una "mega-anotación" que combina tres:
 *
 *   1. @Configuration
 *      → Esta clase puede definir Beans (objetos gestionados por Spring)
 *
 *   2. @EnableAutoConfiguration
 *      → Spring Boot configura automáticamente lo que detecta:
 *        - Tienes H2 en el classpath? → configura base de datos
 *        - Tienes Spring Security?    → activa seguridad
 *        - Tienes Jackson?            → configura JSON
 *
 *   3. @ComponentScan
 *      → Escanea este paquete y sub-paquetes buscando:
 *        @Component, @Service, @Repository, @Controller, etc.
 *        Los registra en el Contexto de Spring (ApplicationContext)
 *
 * ─────────────────────────────────────────────────────────────
 *  ¿QUÉ ES EL CONTEXTO DE SPRING (IoC Container)?
 * ─────────────────────────────────────────────────────────────
 *  Es el "corazón" de Spring. Es un contenedor que:
 *  - Crea los objetos (Beans) que necesita tu app
 *  - Los conecta entre sí (Dependency Injection)
 *  - Gestiona su ciclo de vida
 *
 *  Sin IoC: tú creas los objetos → new LibroService(new LibroRepository())
 *  Con IoC: Spring los crea → tú solo declaras qué necesitas (@Autowired)
 *
 * ─────────────────────────────────────────────────────────────
 *  ARQUITECTURA DEL PROYECTO (Capas)
 * ─────────────────────────────────────────────────────────────
 *
 *   [Cliente/Navegador/Postman]
 *         ↓ HTTP Request
 *   [Controller]     ← Recibe peticiones HTTP, devuelve respuestas
 *         ↓
 *   [Service]        ← Lógica de negocio (reglas del sistema)
 *         ↓
 *   [Repository]     ← Acceso a la base de datos (Spring Data JPA)
 *         ↓
 *   [Base de Datos]  ← H2 (en memoria), MySQL, PostgreSQL, etc.
 *
 * ─────────────────────────────────────────────────────────────
 *  FUNCIONALIDADES DEL PROYECTO
 * ─────────────────────────────────────────────────────────────
 *
 *  ✅ API REST completa (CRUD) con Spring MVC
 *  ✅ Base de datos en memoria (H2) con JPA/Hibernate
 *  ✅ Relaciones entre entidades (OneToMany, ManyToOne)
 *  ✅ Seguridad con JWT (autenticación por tokens)
 *  ✅ Validación de datos de entrada (@Valid)
 *  ✅ Manejo global de errores (@ControllerAdvice)
 *  ✅ Documentación automática (Swagger UI)
 *  ✅ Monitoreo (Spring Actuator)
 *  ✅ Patrón DTO (Data Transfer Object)
 *  ✅ Datos de ejemplo pre-cargados
 *
 * ─────────────────────────────────────────────────────────────
 *  URLS ÚTILES (una vez arrancada la app)
 * ─────────────────────────────────────────────────────────────
 *
 *  🌐 API Base:        http://localhost:8080/api
 *  📚 Swagger UI:      http://localhost:8080/swagger-ui.html
 *  🗄️  H2 Console:     http://localhost:8080/h2-console
 *  💚 Health Check:    http://localhost:8080/actuator/health
 *  📊 Métricas:        http://localhost:8080/actuator/metrics
 *
 */
@SpringBootApplication
public class BibliotecaApplication {

    public static void main(String[] args) {
        /*
         * SpringApplication.run() hace TODO esto automáticamente:
         * 1. Crea el ApplicationContext (contenedor IoC)
         * 2. Registra todos los Beans (@Component, @Service, etc.)
         * 3. Arranca el servidor web embebido (Tomcat por defecto)
         * 4. Aplica la auto-configuración
         * 5. Ejecuta los runners (CommandLineRunner, ApplicationRunner)
         *
         * Nota: Tomcat viene INCLUIDO en el JAR. No necesitas instalarlo.
         */
        SpringApplication.run(BibliotecaApplication.class, args);
    }

}

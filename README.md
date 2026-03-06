# 📚 Biblioteca Digital — Proyecto de Aprendizaje Spring Boot

> Un proyecto completo para aprender Spring Boot con un ejemplo del mundo real.

---

## ¿Qué aprenderás con este proyecto?

| Tecnología/Concepto | ¿Para qué sirve? |
|---|---|
| **Spring Boot** | Arrancar una app Java en segundos con configuración automática |
| **Spring MVC** | Crear APIs REST (endpoints HTTP) |
| **Spring Data JPA** | Acceder a la BD sin escribir SQL (mediante métodos Java) |
| **Hibernate** | ORM que traduce objetos Java ↔ tablas de BD |
| **Spring Security** | Autenticar y autorizar usuarios |
| **JWT** | Tokens seguros para APIs stateless |
| **H2 Database** | BD en memoria para desarrollo y pruebas |
| **Spring Validation** | Validar datos de entrada (@NotBlank, @Email...) |
| **Spring Actuator** | Monitorear la salud y métricas de la app |
| **Swagger/OpenAPI** | Documentar y probar la API desde el navegador |
| **Lombok** | Reducir código repetitivo (getters, setters, builders) |
| **Patrón DTO** | Separar los datos internos de los datos públicos de la API |

---

## Cómo arrancar el proyecto

### Requisitos
- Java 17 o superior
- Maven 3.6+

### Arrancar
```bash
# Desde la raíz del proyecto
mvn spring-boot:run
```

O desde tu IDE (IntelliJ/Eclipse/VSCode): ejecuta `BibliotecaApplication.java`

### URLs disponibles
| URL | Descripción |
|---|---|
| http://localhost:8080/swagger-ui.html | **Swagger UI** — prueba los endpoints |
| http://localhost:8080/h2-console | **H2 Console** — consulta la BD |
| http://localhost:8080/actuator/health | **Health Check** |
| http://localhost:8080/actuator/info | **Info de la app** |

---

## Usuarios pre-cargados

| Email | Contraseña | Rol |
|---|---|---|
| admin@biblioteca.com | Admin1234 | ADMIN |
| juan@email.com | Usuario1234 | USUARIO |
| maria@email.com | Usuario1234 | USUARIO |

---

## Endpoints de la API

### Autenticación (públicos)
```
POST /api/auth/registro  → Registrar nueva cuenta
POST /api/auth/login     → Iniciar sesión (obtener JWT)
```

### Libros (GET público, escritura requiere ADMIN)
```
GET    /api/libros                    → Listar (paginado)
GET    /api/libros/{id}               → Ver detalle
GET    /api/libros/isbn/{isbn}        → Buscar por ISBN
GET    /api/libros/buscar?q=texto     → Búsqueda libre
GET    /api/libros/disponibles        → Solo disponibles
GET    /api/libros/categoria/{id}     → Por categoría
GET    /api/libros/estadisticas/por-categoria → Estadísticas
POST   /api/libros                    → Crear (ADMIN)
PUT    /api/libros/{id}               → Actualizar (ADMIN)
DELETE /api/libros/{id}               → Eliminar (ADMIN)
```

### Autores y Categorías (similar a Libros)

### Préstamos (requiere JWT)
```
GET  /api/prestamos/mis-prestamos  → Mis préstamos
POST /api/prestamos                → Solicitar préstamo
PATCH /api/prestamos/{id}/devolver → Devolver libro
GET  /api/prestamos/vencidos       → Vencidos (ADMIN)
```

---

## Estructura del proyecto

```
src/main/java/com/ejemplo/biblioteca/
├── BibliotecaApplication.java    ← Punto de entrada
├── config/
│   ├── SecurityConfig.java       ← Configuración Spring Security
│   ├── OpenApiConfig.java        ← Configuración Swagger
│   └── DataInitializer.java      ← Datos de ejemplo
├── controller/                   ← Capa HTTP (recibe peticiones)
├── service/                      ← Capa de negocio (reglas)
├── repository/                   ← Capa de datos (acceso a BD)
├── entity/                       ← Entidades JPA (tablas de BD)
├── dto/                          ← Objetos de transferencia de datos
│   ├── request/                  ← DTOs de entrada
│   └── response/                 ← DTOs de salida
├── security/                     ← JWT y filtros de Spring Security
└── exception/                    ← Manejo de errores
```

---

## Flujo de una petición

```
Cliente (Postman/Swagger/Frontend)
        ↓ HTTP Request
  [Spring Security Filter]
        ↓ Verifica JWT
  [Controller] → Deserializa JSON, valida @Valid
        ↓
  [Service] → Lógica de negocio, reglas
        ↓
  [Repository] → Consulta a BD
        ↓
  [H2 Database] → Devuelve datos
        ↑
  [Service] → Mapea Entidad → DTO
        ↑
  [Controller] → ResponseEntity con JSON
        ↑
  Cliente recibe respuesta
```

---

## H2 Console — Ver la base de datos

1. Ve a http://localhost:8080/h2-console
2. JDBC URL: `jdbc:h2:mem:bibliotecadb`
3. User: `sa` | Password: (vacío)
4. Consultas de ejemplo:
   ```sql
   SELECT * FROM LIBROS;
   SELECT * FROM AUTORES;
   SELECT * FROM PRESTAMOS;
   SELECT l.TITULO, a.NOMBRE, a.APELLIDO
   FROM LIBROS l JOIN AUTORES a ON l.AUTOR_ID = a.ID;
   ```

---

## Probar la API con Swagger

1. Abre http://localhost:8080/swagger-ui.html
2. Expande **Autenticación** → `POST /api/auth/login`
3. Introduce: `{"email": "admin@biblioteca.com", "password": "Admin1234"}`
4. Copia el `token` de la respuesta
5. Pulsa el botón **Authorize** (arriba a la derecha)
6. Pega el token y pulsa **Authorize**
7. Ahora puedes usar todos los endpoints protegidos ✅

---

## Conceptos clave de Spring Boot

### IoC (Inversión de Control)
Spring crea y gestiona los objetos por ti. Tú declaras qué necesitas con `@Autowired` o en el constructor, y Spring lo inyecta automáticamente.

### Auto-configuración
Spring Boot detecta las librerías en el classpath y las configura automáticamente. Tienes JPA? Configura Hibernate. Tienes H2? Configura la BD.

### Anotaciones principales
```java
@SpringBootApplication  // Activa todo
@RestController         // Este clase es un controlador REST
@Service                // Esta clase es un servicio de negocio
@Repository             // Esta clase accede a la BD
@Component              // Bean genérico de Spring
@Autowired              // Inyecta dependencias
@Transactional          // Gestión de transacciones
@Entity                 // Esta clase es una tabla de BD
```

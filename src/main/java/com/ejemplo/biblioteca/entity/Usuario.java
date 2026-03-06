package com.ejemplo.biblioteca.entity;

import com.ejemplo.biblioteca.entity.enums.Rol;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ╔══════════════════════════════════════════════╗
 * ║         ENTIDAD JPA: USUARIO                ║
 * ╚══════════════════════════════════════════════╝
 *
 * Representa a los usuarios del sistema.
 * Puede ser un administrador (ROLE_ADMIN) o usuario normal (ROLE_USUARIO).
 *
 * La contraseña NUNCA se guarda en texto plano.
 * Se guarda un hash bcrypt: "$2a$10$..."
 * Spring Security compara el hash, no la contraseña.
 *
 * ─────────────────────────────────────────────
 *  NOTA SOBRE @Enumerated
 * ─────────────────────────────────────────────
 *  EnumType.STRING → guarda "ROLE_ADMIN" en BD (texto legible)
 *  EnumType.ORDINAL → guarda 0, 1, 2... (frágil si cambias el orden)
 *  Siempre usa STRING para mayor seguridad.
 */
@Entity
@Table(name = "usuarios")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /**
     * Contraseña hasheada con BCrypt.
     * @JsonIgnore → NUNCA se serializa a JSON (nunca se manda al cliente)
     */
    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Rol rol = Rol.ROLE_USUARIO;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @CreationTimestamp
    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    /**
     * Historial de préstamos del usuario.
     * @JsonIgnore → evita recursión infinita Usuario → Prestamo → Usuario...
     */
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Prestamo> prestamos = new ArrayList<>();

    /**
     * Nombre completo calculado (no guardado en BD).
     *
     * @Transient → Este campo NO tiene columna en la BD.
     *              Solo existe en el objeto Java.
     */
    @Transient
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

}

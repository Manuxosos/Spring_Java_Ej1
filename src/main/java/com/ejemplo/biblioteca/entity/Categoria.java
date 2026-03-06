package com.ejemplo.biblioteca.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * ╔══════════════════════════════════════════════╗
 * ║        ENTIDAD JPA: CATEGORÍA               ║
 * ╚══════════════════════════════════════════════╝
 *
 * Representa las categorías a las que puede pertenecer un libro.
 * Ejemplos: Ficción, Ciencia, Historia, Programación, etc.
 *
 * Relación: Una categoría tiene muchos libros.
 *           Un libro pertenece a una categoría.
 */
@Entity
@Table(name = "categorias")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * unique = true → El nombre de la categoría no puede repetirse.
     * A nivel de BD, esto crea un índice UNIQUE.
     */
    @Column(nullable = false, length = 100, unique = true)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Libro> libros = new ArrayList<>();

}

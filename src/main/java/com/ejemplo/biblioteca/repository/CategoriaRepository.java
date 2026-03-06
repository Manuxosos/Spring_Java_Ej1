package com.ejemplo.biblioteca.repository;

import com.ejemplo.biblioteca.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para Categorías.
 *
 * Hereda todos los métodos CRUD de JpaRepository.
 * Solo añadimos los métodos específicos que necesitamos.
 */
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByNombreIgnoreCase(String nombre);

    List<Categoria> findByNombreContainingIgnoreCase(String texto);

    boolean existsByNombreIgnoreCase(String nombre);

}

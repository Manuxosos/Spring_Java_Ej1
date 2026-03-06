package com.ejemplo.biblioteca.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * DTO de respuesta para Autor.
 *
 * Solo incluimos los campos que queremos exponer al cliente.
 * Omitimos: relaciones internas, campos técnicos, etc.
 *
 * @Builder → permite crear objetos con el patrón builder:
 *   AutorResponseDTO.builder()
 *       .id(autor.getId())
 *       .nombre(autor.getNombre())
 *       .build();
 */
@Data
@Builder
public class AutorResponseDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String nacionalidad;
    private String biografia;
    private Integer cantidadLibros;
}

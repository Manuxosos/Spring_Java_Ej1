package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.dto.request.CategoriaRequestDTO;
import com.ejemplo.biblioteca.dto.response.CategoriaResponseDTO;
import com.ejemplo.biblioteca.entity.Categoria;
import com.ejemplo.biblioteca.exception.BusinessException;
import com.ejemplo.biblioteca.exception.ResourceNotFoundException;
import com.ejemplo.biblioteca.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<CategoriaResponseDTO> obtenerTodas() {
        return categoriaRepository.findAll()
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    public CategoriaResponseDTO obtenerPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", "id", id));
        return mapearAResponseDTO(categoria);
    }

    public List<CategoriaResponseDTO> buscar(String texto) {
        return categoriaRepository.findByNombreContainingIgnoreCase(texto)
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    @Transactional
    public CategoriaResponseDTO crear(CategoriaRequestDTO dto) {
        if (categoriaRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new BusinessException("Ya existe una categoría con el nombre: " + dto.getNombre());
        }

        Categoria categoria = Categoria.builder()
                .nombre(dto.getNombre())
                .descripcion(dto.getDescripcion())
                .build();

        return mapearAResponseDTO(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponseDTO actualizar(Long id, CategoriaRequestDTO dto) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", "id", id));

        categoriaRepository.findByNombreIgnoreCase(dto.getNombre())
                .filter(c -> !c.getId().equals(id))
                .ifPresent(c -> {
                    throw new BusinessException("Ya existe otra categoría con ese nombre");
                });

        categoria.setNombre(dto.getNombre());
        categoria.setDescripcion(dto.getDescripcion());

        return mapearAResponseDTO(categoriaRepository.save(categoria));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", "id", id));

        if (!categoria.getLibros().isEmpty()) {
            throw new BusinessException(
                    "No se puede eliminar la categoría porque tiene " +
                    categoria.getLibros().size() + " libro(s) asociado(s)."
            );
        }

        categoriaRepository.delete(categoria);
    }

    private CategoriaResponseDTO mapearAResponseDTO(Categoria categoria) {
        return CategoriaResponseDTO.builder()
                .id(categoria.getId())
                .nombre(categoria.getNombre())
                .descripcion(categoria.getDescripcion())
                .cantidadLibros(categoria.getLibros().size())
                .build();
    }

}

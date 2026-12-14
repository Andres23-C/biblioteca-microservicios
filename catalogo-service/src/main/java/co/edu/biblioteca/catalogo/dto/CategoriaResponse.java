package co.edu.biblioteca.catalogo.dto;

import co.edu.biblioteca.catalogo.model.Categoria;

public record CategoriaResponse(Long id, String nombre) {
    public static CategoriaResponse de(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre());
    }
}

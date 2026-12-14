package co.edu.biblioteca.catalogo.dto;

import co.edu.biblioteca.catalogo.model.Ejemplar;

public record EjemplarResponse(Long id, String codigo, Ejemplar.Estado estado, Long libroId) {
    public static EjemplarResponse de(Ejemplar e) {
        return new EjemplarResponse(e.getId(), e.getCodigo(), e.getEstado(), e.getLibro().getId());
    }
}

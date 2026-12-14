package co.edu.biblioteca.catalogo.dto;

import co.edu.biblioteca.catalogo.model.Ejemplar;
import co.edu.biblioteca.catalogo.model.Libro;

public record LibroResponse(Long id, String titulo, String autor, Long categoriaId, String categoria,
        long disponibles) {
    public static LibroResponse de(Libro l) {
        long disponibles = l.getEjemplares().stream()
                .filter(e -> e.getEstado() == Ejemplar.Estado.DISPONIBLE).count();
        return new LibroResponse(l.getId(), l.getTitulo(), l.getAutor(),
                l.getCategoria().getId(), l.getCategoria().getNombre(), disponibles);
    }
}

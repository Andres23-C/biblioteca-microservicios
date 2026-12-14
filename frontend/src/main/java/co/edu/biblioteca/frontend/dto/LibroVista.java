package co.edu.biblioteca.frontend.dto;

/** Libro con la disponibilidad real: ejemplares aptos menos los que están prestados ahora. */
public record LibroVista(Long id, String titulo, String autor, Long categoriaId, String categoria,
        long aptos, long prestados, long disponibles) { }

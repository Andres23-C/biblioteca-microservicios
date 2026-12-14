package co.edu.biblioteca.frontend.dto;

/** Libro tal como lo devuelve el catálogo. "disponibles" son los ejemplares en buen estado (no prestados aún descontados). */
public record Libro(Long id, String titulo, String autor, Long categoriaId, String categoria, long disponibles) { }

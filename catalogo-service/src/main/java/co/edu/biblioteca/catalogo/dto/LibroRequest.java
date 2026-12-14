package co.edu.biblioteca.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LibroRequest(@NotBlank String titulo, @NotBlank String autor, @NotNull Long categoriaId) { }

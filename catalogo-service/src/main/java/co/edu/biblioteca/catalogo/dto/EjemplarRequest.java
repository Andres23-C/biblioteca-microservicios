package co.edu.biblioteca.catalogo.dto;

import co.edu.biblioteca.catalogo.model.Ejemplar;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EjemplarRequest(@NotBlank String codigo, @NotNull Ejemplar.Estado estado) { }

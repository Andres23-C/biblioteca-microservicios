package co.edu.biblioteca.usuarios.dto;

import co.edu.biblioteca.usuarios.model.Lector;
import jakarta.validation.constraints.*;

public record LectorRequest(@NotBlank String nombre, @NotBlank String documento,
        @NotBlank @Email String email, @NotNull Lector.Tipo tipo) { }

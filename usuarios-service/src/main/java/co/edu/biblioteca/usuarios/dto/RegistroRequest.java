package co.edu.biblioteca.usuarios.dto;

import co.edu.biblioteca.usuarios.model.Lector;
import jakarta.validation.constraints.*;

public record RegistroRequest(@NotBlank String nombre, @NotBlank String documento,
        @NotBlank @Email String email, @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull Lector.Tipo tipo) { }

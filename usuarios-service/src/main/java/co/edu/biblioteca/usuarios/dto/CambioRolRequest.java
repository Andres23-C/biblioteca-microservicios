package co.edu.biblioteca.usuarios.dto;

import co.edu.biblioteca.usuarios.model.Usuario;
import jakarta.validation.constraints.NotNull;

public record CambioRolRequest(@NotNull Usuario.Rol rol) { }

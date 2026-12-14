package co.edu.biblioteca.prestamos.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record PrestamoRequest(@NotNull Long lectorId, @NotNull Long libroId, @NotNull LocalDate fechaSalida,
        @NotNull LocalDate fechaLimite, LocalDate fechaDevolucion) { }

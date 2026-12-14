package co.edu.biblioteca.frontend.dto;

import java.time.LocalDate;

public record NuevoPrestamo(Long lectorId, Long libroId, LocalDate fechaSalida, LocalDate fechaLimite) { }

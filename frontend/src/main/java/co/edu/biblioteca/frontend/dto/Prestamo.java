package co.edu.biblioteca.frontend.dto;

import java.time.LocalDate;

public record Prestamo(Long id, Long lectorId, Long libroId, LocalDate fechaSalida, LocalDate fechaLimite, LocalDate fechaDevolucion) { }

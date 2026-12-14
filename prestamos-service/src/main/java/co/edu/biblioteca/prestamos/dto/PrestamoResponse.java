package co.edu.biblioteca.prestamos.dto;

import co.edu.biblioteca.prestamos.model.Prestamo;
import java.time.LocalDate;

public record PrestamoResponse(Long id, Long lectorId, Long libroId, LocalDate fechaSalida,
        LocalDate fechaLimite, LocalDate fechaDevolucion) {
    public static PrestamoResponse de(Prestamo p) {
        return new PrestamoResponse(p.getId(), p.getLectorId(), p.getLibroId(), p.getFechaSalida(),
                p.getFechaLimite(), p.getFechaDevolucion());
    }
}

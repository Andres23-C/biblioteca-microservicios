package co.edu.biblioteca.prestamos.service;

import co.edu.biblioteca.prestamos.dto.PrestamoRequest;
import co.edu.biblioteca.prestamos.dto.PrestamoResponse;
import co.edu.biblioteca.prestamos.model.Prestamo;
import co.edu.biblioteca.prestamos.repository.PrestamoRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PrestamoService {
    private final PrestamoRepository prestamos;
    private final ServiciosExternos externos;

    public PrestamoService(PrestamoRepository prestamos, ServiciosExternos externos) {
        this.prestamos = prestamos;
        this.externos = externos;
    }

    public List<PrestamoResponse> listar() {
        return prestamos.findAll().stream().map(PrestamoResponse::de).toList();
    }

    public PrestamoResponse obtener(Long id) {
        return PrestamoResponse.de(buscar(id));
    }

    public PrestamoResponse crear(PrestamoRequest datos, String token) {
        return guardar(new Prestamo(), datos, token);
    }

    public PrestamoResponse actualizar(Long id, PrestamoRequest datos, String token) {
        return guardar(buscar(id), datos, token);
    }

    public PrestamoResponse devolver(Long id) {
        var prestamo = buscar(id);
        if (prestamo.getFechaDevolucion() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El préstamo ya fue devuelto");
        }
        prestamo.setFechaDevolucion(LocalDate.now());
        return PrestamoResponse.de(prestamo);
    }

    public void eliminar(Long id) {
        prestamos.delete(buscar(id));
    }

    private PrestamoResponse guardar(Prestamo prestamo, PrestamoRequest datos, String token) {
        if (datos.fechaLimite().isBefore(datos.fechaSalida())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha límite no puede ser anterior a la de salida");
        }
        externos.validarLector(datos.lectorId(), token);
        var libro = externos.obtenerLibro(datos.libroId(), token);

        if (datos.fechaDevolucion() == null) {
            var activos = prestamos.findByLibroIdAndFechaDevolucionIsNull(datos.libroId()).stream()
                    .filter(p -> !p.getId().equals(prestamo.getId()))
                    .toList();
            if (activos.stream().anyMatch(p -> p.getLectorId().equals(datos.lectorId()))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El lector ya tiene este libro");
            }
            if (activos.size() >= libro.disponibles()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "No hay ejemplares disponibles");
            }
        }
        prestamo.setLectorId(datos.lectorId());
        prestamo.setLibroId(datos.libroId());
        prestamo.setFechaSalida(datos.fechaSalida());
        prestamo.setFechaLimite(datos.fechaLimite());
        prestamo.setFechaDevolucion(datos.fechaDevolucion());
        return PrestamoResponse.de(prestamos.save(prestamo));
    }

    private Prestamo buscar(Long id) {
        return prestamos.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Préstamo no encontrado"));
    }
}

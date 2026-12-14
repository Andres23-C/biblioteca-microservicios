package co.edu.biblioteca.prestamos.repository;

import co.edu.biblioteca.prestamos.model.Prestamo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    /** Préstamos de un libro que aún no se han devuelto. */
    List<Prestamo> findByLibroIdAndFechaDevolucionIsNull(Long libroId);
}

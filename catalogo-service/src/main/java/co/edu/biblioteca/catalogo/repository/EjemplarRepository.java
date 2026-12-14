package co.edu.biblioteca.catalogo.repository;

import co.edu.biblioteca.catalogo.model.Ejemplar;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EjemplarRepository extends JpaRepository<Ejemplar, Long> {
    List<Ejemplar> findByLibroId(Long libroId);

    Optional<Ejemplar> findByIdAndLibroId(Long id, Long libroId);
}

package co.edu.biblioteca.usuarios.repository;

import co.edu.biblioteca.usuarios.model.Lector;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LectorRepository extends JpaRepository<Lector, Long> {
}

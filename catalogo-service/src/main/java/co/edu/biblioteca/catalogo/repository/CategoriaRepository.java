package co.edu.biblioteca.catalogo.repository;

import co.edu.biblioteca.catalogo.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {}

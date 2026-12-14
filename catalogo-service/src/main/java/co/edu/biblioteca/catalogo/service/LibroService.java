package co.edu.biblioteca.catalogo.service;

import co.edu.biblioteca.catalogo.dto.*;
import co.edu.biblioteca.catalogo.model.*;
import co.edu.biblioteca.catalogo.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class LibroService {
    private final LibroRepository libros;
    private final CategoriaService categorias;

    public LibroService(LibroRepository libros, CategoriaService categorias) {
        this.libros = libros;
        this.categorias = categorias;
    }

    public List<LibroResponse> listar() {
        return libros.findAll().stream().map(LibroResponse::de).toList();
    }

    public LibroResponse obtener(Long id) {
        return LibroResponse.de(buscar(id));
    }

    public LibroResponse crear(LibroRequest datos) {
        return LibroResponse.de(libros.save(copiar(datos, new Libro())));
    }

    public LibroResponse actualizar(Long id, LibroRequest datos) {
        return LibroResponse.de(libros.saveAndFlush(copiar(datos, buscar(id))));
    }

    public void eliminar(Long id) {
        libros.delete(buscar(id));
    }

    Libro buscar(Long id) {
        return libros.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));
    }

    private Libro copiar(LibroRequest datos, Libro libro) {
        libro.setTitulo(datos.titulo());
        libro.setAutor(datos.autor());
        libro.setCategoria(categorias.buscar(datos.categoriaId()));
        return libro;
    }
}

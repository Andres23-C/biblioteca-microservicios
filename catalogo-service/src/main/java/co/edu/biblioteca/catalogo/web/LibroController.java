package co.edu.biblioteca.catalogo.web;

import co.edu.biblioteca.catalogo.dto.LibroRequest;
import co.edu.biblioteca.catalogo.dto.LibroResponse;
import co.edu.biblioteca.catalogo.service.LibroService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/libros")
public class LibroController {
    private final LibroService libros;

    public LibroController(LibroService libros) {
        this.libros = libros;
    }

    @GetMapping
    public List<LibroResponse> listar() {
        return libros.listar();
    }

    @GetMapping("/{id}")
    public LibroResponse obtener(@PathVariable Long id) {
        return libros.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LibroResponse crear(@Valid @RequestBody LibroRequest datos) {
        return libros.crear(datos);
    }

    @PutMapping("/{id}")
    public LibroResponse actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest datos) {
        return libros.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        libros.eliminar(id);
    }
}

package co.edu.biblioteca.catalogo.web;

import co.edu.biblioteca.catalogo.dto.EjemplarRequest;
import co.edu.biblioteca.catalogo.dto.EjemplarResponse;
import co.edu.biblioteca.catalogo.service.EjemplarService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/libros/{libroId}/ejemplares")
public class EjemplarController {
    private final EjemplarService ejemplares;

    public EjemplarController(EjemplarService ejemplares) {
        this.ejemplares = ejemplares;
    }

    @GetMapping
    public List<EjemplarResponse> listar(@PathVariable Long libroId) {
        return ejemplares.listar(libroId);
    }

    @GetMapping("/{id}")
    public EjemplarResponse obtener(@PathVariable Long libroId, @PathVariable Long id) {
        return ejemplares.obtener(libroId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EjemplarResponse crear(@PathVariable Long libroId, @Valid @RequestBody EjemplarRequest datos) {
        return ejemplares.crear(libroId, datos);
    }

    @PutMapping("/{id}")
    public EjemplarResponse actualizar(@PathVariable Long libroId, @PathVariable Long id,
            @Valid @RequestBody EjemplarRequest datos) {
        return ejemplares.actualizar(libroId, id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long libroId, @PathVariable Long id) {
        ejemplares.eliminar(libroId, id);
    }
}

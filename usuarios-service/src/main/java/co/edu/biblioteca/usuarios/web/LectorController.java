package co.edu.biblioteca.usuarios.web;

import co.edu.biblioteca.usuarios.dto.LectorRequest;
import co.edu.biblioteca.usuarios.dto.LectorResponse;
import co.edu.biblioteca.usuarios.service.LectorService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lectores")
public class LectorController {

    private final LectorService lectores;

    public LectorController(LectorService lectores) {
        this.lectores = lectores;
    }

    @GetMapping
    public List<LectorResponse> listar() {
        return lectores.listar();
    }

    @GetMapping("/{id}")
    public LectorResponse obtener(@PathVariable Long id) {
        return lectores.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LectorResponse crear(@Valid @RequestBody LectorRequest datos) {
        return lectores.crear(datos);
    }

    @PutMapping("/{id}")
    public LectorResponse actualizar(@PathVariable Long id, @Valid @RequestBody LectorRequest datos) {
        return lectores.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        lectores.eliminar(id);
    }
}

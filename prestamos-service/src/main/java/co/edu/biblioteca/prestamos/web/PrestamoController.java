package co.edu.biblioteca.prestamos.web;

import co.edu.biblioteca.prestamos.dto.PrestamoRequest;
import co.edu.biblioteca.prestamos.dto.PrestamoResponse;
import co.edu.biblioteca.prestamos.service.PrestamoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {
    private final PrestamoService prestamos;

    public PrestamoController(PrestamoService prestamos) {
        this.prestamos = prestamos;
    }

    @GetMapping
    public List<PrestamoResponse> listar() {
        return prestamos.listar();
    }

    @GetMapping("/{id}")
    public PrestamoResponse obtener(@PathVariable Long id) {
        return prestamos.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrestamoResponse crear(@Valid @RequestBody PrestamoRequest datos,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {
        return prestamos.crear(datos, token);
    }

    @PutMapping("/{id}")
    public PrestamoResponse actualizar(@PathVariable Long id, @Valid @RequestBody PrestamoRequest datos,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {
        return prestamos.actualizar(id, datos, token);
    }

    @PutMapping("/{id}/devolucion")
    public PrestamoResponse devolver(@PathVariable Long id) {
        return prestamos.devolver(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        prestamos.eliminar(id);
    }
}

package co.edu.biblioteca.usuarios.web;

import co.edu.biblioteca.usuarios.model.Lector;
import co.edu.biblioteca.usuarios.repository.LectorRepository;
import co.edu.biblioteca.usuarios.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/lectores")
public class LectorController {

    public record Datos(@NotBlank String nombre, @NotBlank String documento,
                        @NotBlank @Email String email, @NotNull Lector.Tipo tipo) { }

    private final LectorRepository lectores;
    private final UsuarioRepository usuarios;

    public LectorController(LectorRepository lectores, UsuarioRepository usuarios) {
        this.lectores = lectores;
        this.usuarios = usuarios;
    }

    @GetMapping
    public List<Lector> listar() {
        return lectores.findAll();
    }

    @GetMapping("/{id}")
    public Lector obtener(@PathVariable Long id) {
        return buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Lector crear(@Valid @RequestBody Datos datos) {
        return lectores.save(copiar(datos, new Lector()));
    }

    @PutMapping("/{id}")
    @Transactional
    public Lector actualizar(@PathVariable Long id, @Valid @RequestBody Datos datos) {
        var lector = copiar(datos, buscar(id));
        // El email de acceso se mantiene igual al de la ficha.
        usuarios.findByLectorId(id).ifPresent(u -> u.setEmail(datos.email()));
        return lectores.save(lector);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void eliminar(@PathVariable Long id) {
        var lector = buscar(id);
        usuarios.findByLectorId(id).ifPresent(usuarios::delete);
        lectores.delete(lector);
    }

    private Lector buscar(Long id) {
        return lectores.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lector no encontrado"));
    }

    private Lector copiar(Datos datos, Lector lector) {
        lector.setNombre(datos.nombre());
        lector.setDocumento(datos.documento());
        lector.setEmail(datos.email());
        lector.setTipo(datos.tipo());
        return lector;
    }
}

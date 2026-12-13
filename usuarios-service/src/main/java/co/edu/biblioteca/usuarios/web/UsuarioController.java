package co.edu.biblioteca.usuarios.web;

import co.edu.biblioteca.usuarios.model.Usuario;
import co.edu.biblioteca.usuarios.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Gestión de cuentas y roles (solo ADMIN). Nunca expone el hash. */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    public record Vista(Long id, String email, Usuario.Rol rol) {
        static Vista de(Usuario u) {
            return new Vista(u.getId(), u.getEmail(), u.getRol());
        }
    }

    public record CambioRol(@NotNull Usuario.Rol rol) { }

    private final UsuarioRepository usuarios;

    public UsuarioController(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    public List<Vista> listar() {
        return usuarios.findAll().stream().map(Vista::de).toList();
    }

    @PutMapping("/{id}/rol")
    public Vista cambiarRol(@PathVariable Long id, @Valid @RequestBody CambioRol cambio) {
        var usuario = usuarios.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        usuario.setRol(cambio.rol());
        return Vista.de(usuarios.save(usuario));
    }
}

package co.edu.biblioteca.usuarios.web;

import co.edu.biblioteca.usuarios.dto.CambioRolRequest;
import co.edu.biblioteca.usuarios.dto.UsuarioResponse;
import co.edu.biblioteca.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** Gestión de cuentas y roles (solo ADMIN). */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarios.listar();
    }

    @PutMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @Valid @RequestBody CambioRolRequest cambio) {
        return usuarios.cambiarRol(id, cambio.rol());
    }
}

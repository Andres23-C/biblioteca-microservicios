package co.edu.biblioteca.usuarios.web;

import co.edu.biblioteca.usuarios.dto.*;
import co.edu.biblioteca.usuarios.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse registro(@Valid @RequestBody RegistroRequest datos) {
        return auth.registrar(datos);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest datos) {
        return auth.login(datos);
    }
}

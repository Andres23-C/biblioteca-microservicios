package co.edu.biblioteca.usuarios.web;

import co.edu.biblioteca.usuarios.model.Lector;
import co.edu.biblioteca.usuarios.model.Usuario;
import co.edu.biblioteca.usuarios.repository.LectorRepository;
import co.edu.biblioteca.usuarios.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record Registro(@NotBlank String nombre, @NotBlank String documento,
                           @NotBlank @Email String email,
                           @NotBlank @Size(min = 8, max = 72) String password,
                           @NotNull Lector.Tipo tipo) { }

    public record Login(@NotBlank String email, @NotBlank String password) { }

    public record Token(String token, String rol) { }

    private final UsuarioRepository usuarios;
    private final LectorRepository lectores;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;
    private final long minutos;

    public AuthController(UsuarioRepository usuarios, LectorRepository lectores,
                          PasswordEncoder encoder, JwtEncoder jwtEncoder,
                          @Value("${app.jwt.minutos}") long minutos) {
        this.usuarios = usuarios;
        this.lectores = lectores;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
        this.minutos = minutos;
    }

    /** El registro público siempre crea cuentas con rol LECTOR. */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Token registro(@Valid @RequestBody Registro datos) {
        if (usuarios.existsByEmail(datos.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }
        var lector = new Lector();
        lector.setNombre(datos.nombre());
        lector.setDocumento(datos.documento());
        lector.setEmail(datos.email());
        lector.setTipo(datos.tipo());
        lectores.save(lector);

        return emitir(usuarios.save(new Usuario(
                datos.email(), encoder.encode(datos.password()), Usuario.Rol.LECTOR, lector)));
    }

    @PostMapping("/login")
    public Token login(@Valid @RequestBody Login datos) {
        return usuarios.findByEmail(datos.email())
                .filter(u -> encoder.matches(datos.password(), u.getPasswordHash()))
                .map(this::emitir)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));
    }

    private Token emitir(Usuario u) {
        var ahora = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject(u.getEmail())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutos, ChronoUnit.MINUTES))
                .claim("rol", u.getRol().name())
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var jwt = jwtEncoder.encode(JwtEncoderParameters.from(header, claims));
        return new Token(jwt.getTokenValue(), u.getRol().name());
    }
}

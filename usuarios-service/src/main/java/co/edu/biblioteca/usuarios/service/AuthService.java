package co.edu.biblioteca.usuarios.service;

import co.edu.biblioteca.usuarios.dto.*;
import co.edu.biblioteca.usuarios.model.Lector;
import co.edu.biblioteca.usuarios.model.Usuario;
import co.edu.biblioteca.usuarios.repository.LectorRepository;
import co.edu.biblioteca.usuarios.repository.UsuarioRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final LectorRepository lectores;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;
    private final long minutos;

    public AuthService(UsuarioRepository usuarios, LectorRepository lectores,
                       PasswordEncoder encoder, JwtEncoder jwtEncoder,
                       @Value("${app.jwt.minutos}") long minutos) {
        this.usuarios = usuarios;
        this.lectores = lectores;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
        this.minutos = minutos;
    }

    /** El registro público siempre crea cuentas con rol LECTOR. */
    @Transactional
    public TokenResponse registrar(RegistroRequest datos) {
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

    public TokenResponse login(LoginRequest datos) {
        return usuarios.findByEmail(datos.email())
                .filter(u -> encoder.matches(datos.password(), u.getPasswordHash()))
                .map(this::emitir)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));
    }

    private TokenResponse emitir(Usuario u) {
        var ahora = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject(u.getEmail())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutos, ChronoUnit.MINUTES))
                .claim("rol", u.getRol().name())
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var jwt = jwtEncoder.encode(JwtEncoderParameters.from(header, claims));
        return new TokenResponse(jwt.getTokenValue(), u.getRol().name());
    }
}

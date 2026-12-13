package co.edu.biblioteca.usuarios.config;

import co.edu.biblioteca.usuarios.model.Usuario;
import co.edu.biblioteca.usuarios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Crea el primer administrador si todavía no existe. */
@Component
public class AdminInicial implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminInicial(UsuarioRepository usuarios, PasswordEncoder encoder,
                        @Value("${app.admin.email}") String email,
                        @Value("${app.admin.password}") String password) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (!usuarios.existsByEmail(email)) {
            usuarios.save(new Usuario(email, encoder.encode(password), Usuario.Rol.ADMIN, null));
        }
    }
}

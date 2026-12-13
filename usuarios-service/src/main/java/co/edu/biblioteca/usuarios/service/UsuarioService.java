package co.edu.biblioteca.usuarios.service;

import co.edu.biblioteca.usuarios.dto.UsuarioResponse;
import co.edu.biblioteca.usuarios.model.Usuario;
import co.edu.biblioteca.usuarios.repository.UsuarioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarios;

    public UsuarioService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public List<UsuarioResponse> listar() {
        return usuarios.findAll().stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse cambiarRol(Long id, Usuario.Rol rol) {
        var usuario = usuarios.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        usuario.setRol(rol);
        return UsuarioResponse.de(usuario);
    }
}

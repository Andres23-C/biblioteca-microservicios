package co.edu.biblioteca.usuarios.service;

import co.edu.biblioteca.usuarios.dto.LectorRequest;
import co.edu.biblioteca.usuarios.dto.LectorResponse;
import co.edu.biblioteca.usuarios.model.Lector;
import co.edu.biblioteca.usuarios.repository.LectorRepository;
import co.edu.biblioteca.usuarios.repository.UsuarioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class LectorService {

    private final LectorRepository lectores;
    private final UsuarioRepository usuarios;

    public LectorService(LectorRepository lectores, UsuarioRepository usuarios) {
        this.lectores = lectores;
        this.usuarios = usuarios;
    }

    public List<LectorResponse> listar() {
        return lectores.findAll().stream().map(LectorResponse::de).toList();
    }

    public LectorResponse obtener(Long id) {
        return LectorResponse.de(buscar(id));
    }

    public LectorResponse crear(LectorRequest datos) {
        return LectorResponse.de(lectores.save(copiar(datos, new Lector())));
    }

    public LectorResponse actualizar(Long id, LectorRequest datos) {
        var lector = copiar(datos, buscar(id));
        // El email de acceso se mantiene igual al de la ficha.
        usuarios.findByLectorId(id).ifPresent(u -> u.setEmail(datos.email()));
        return LectorResponse.de(lectores.save(lector));
    }

    public void eliminar(Long id) {
        var lector = buscar(id);
        usuarios.findByLectorId(id).ifPresent(usuarios::delete);
        lectores.delete(lector);
    }

    private Lector buscar(Long id) {
        return lectores.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lector no encontrado"));
    }

    private Lector copiar(LectorRequest datos, Lector lector) {
        lector.setNombre(datos.nombre());
        lector.setDocumento(datos.documento());
        lector.setEmail(datos.email());
        lector.setTipo(datos.tipo());
        return lector;
    }
}

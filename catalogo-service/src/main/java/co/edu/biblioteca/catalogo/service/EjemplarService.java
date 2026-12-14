package co.edu.biblioteca.catalogo.service;

import co.edu.biblioteca.catalogo.dto.*;
import co.edu.biblioteca.catalogo.model.*;
import co.edu.biblioteca.catalogo.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class EjemplarService {
    private final EjemplarRepository ejemplares;
    private final LibroService libros;

    public EjemplarService(EjemplarRepository ejemplares, LibroService libros) {
        this.ejemplares = ejemplares;
        this.libros = libros;
    }

    public List<EjemplarResponse> listar(Long libroId) {
        libros.buscar(libroId);
        return ejemplares.findByLibroId(libroId).stream().map(EjemplarResponse::de).toList();
    }

    public EjemplarResponse obtener(Long libroId, Long id) {
        return EjemplarResponse.de(buscar(libroId, id));
    }

    public EjemplarResponse crear(Long libroId, EjemplarRequest datos) {
        var ejemplar = new Ejemplar();
        ejemplar.setLibro(libros.buscar(libroId));
        return guardar(ejemplar, datos);
    }

    public EjemplarResponse actualizar(Long libroId, Long id, EjemplarRequest datos) {
        return guardar(buscar(libroId, id), datos);
    }

    public void eliminar(Long libroId, Long id) {
        ejemplares.delete(buscar(libroId, id));
    }

    private EjemplarResponse guardar(Ejemplar ejemplar, EjemplarRequest datos) {
        ejemplar.setCodigo(datos.codigo());
        ejemplar.setEstado(datos.estado());
        return EjemplarResponse.de(ejemplares.saveAndFlush(ejemplar));
    }

    private Ejemplar buscar(Long libroId, Long id) {
        return ejemplares.findByIdAndLibroId(id, libroId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ejemplar no encontrado"));
    }
}

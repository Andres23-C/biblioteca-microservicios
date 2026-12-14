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
public class CategoriaService {
    private final CategoriaRepository categorias;

    public CategoriaService(CategoriaRepository categorias) {
        this.categorias = categorias;
    }

    public List<CategoriaResponse> listar() {
        return categorias.findAll().stream().map(CategoriaResponse::de).toList();
    }

    public CategoriaResponse obtener(Long id) {
        return CategoriaResponse.de(buscar(id));
    }

    public CategoriaResponse crear(CategoriaRequest datos) {
        var categoria = new Categoria();
        categoria.setNombre(datos.nombre());
        return CategoriaResponse.de(categorias.save(categoria));
    }

    public CategoriaResponse actualizar(Long id, CategoriaRequest datos) {
        var categoria = buscar(id);
        categoria.setNombre(datos.nombre());
        return CategoriaResponse.de(categorias.saveAndFlush(categoria));
    }

    public void eliminar(Long id) {
        categorias.delete(buscar(id));
    }

    Categoria buscar(Long id) {
        return categorias.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
    }
}

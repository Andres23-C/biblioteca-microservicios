package co.edu.biblioteca.frontend.service;

import co.edu.biblioteca.frontend.dto.*;
import java.util.HashMap;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/** Todas las llamadas van al API Gateway. */
@Service
public class ApiClient {
    private final RestClient api;

    public ApiClient(@Value("${app.gateway-url}") String url) {
        this.api = RestClient.builder().baseUrl(url).build();
    }

    public Sesion login(String email, String password) {
        return api.post().uri("/api/auth/login")
                .body(new Credenciales(email, password))
                .retrieve().body(Sesion.class);
    }

    // ---- Libros ----

    public List<Libro> libros(String token) {
        return lista("/api/libros", token, new ParameterizedTypeReference<List<Libro>>() { });
    }

    public Libro libro(Long id, String token) {
        return api.get().uri("/api/libros/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(token))
                .retrieve().body(Libro.class);
    }

    /** Libros con la disponibilidad real (aptos menos prestados). */
    public List<LibroVista> librosConDisponibilidad(String token) {
        var activos = new HashMap<Long, Long>();
        try {
            for (Prestamo p : prestamos(token)) {
                if (p.fechaDevolucion() == null) activos.merge(p.libroId(), 1L, Long::sum);
            }
        } catch (HttpClientErrorException.Forbidden e) {
            // Sin permiso para ver préstamos: se muestran los ejemplares aptos.
        }
        return libros(token).stream().map(l -> {
            long prestados = activos.getOrDefault(l.id(), 0L);
            return new LibroVista(l.id(), l.titulo(), l.autor(), l.categoriaId(), l.categoria(),
                    l.disponibles(), prestados, Math.max(0, l.disponibles() - prestados));
        }).toList();
    }

    public Libro crearLibro(LibroForm datos, String token) {
        return api.post().uri("/api/libros").header(HttpHeaders.AUTHORIZATION, bearer(token))
                .body(datos).retrieve().body(Libro.class);
    }

    public void actualizarLibro(Long id, LibroForm datos, String token) {
        api.put().uri("/api/libros/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(token))
                .body(datos).retrieve().toBodilessEntity();
    }

    public void eliminarLibro(Long id, String token) {
        api.delete().uri("/api/libros/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(token))
                .retrieve().toBodilessEntity();
    }

    // ---- Categorías ----

    public List<Categoria> categorias(String token) {
        return lista("/api/categorias", token, new ParameterizedTypeReference<List<Categoria>>() { });
    }

    public Categoria categoria(Long id, String token) {
        return api.get().uri("/api/categorias/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(token))
                .retrieve().body(Categoria.class);
    }

    public void crearCategoria(CategoriaForm datos, String token) {
        api.post().uri("/api/categorias").header(HttpHeaders.AUTHORIZATION, bearer(token))
                .body(datos).retrieve().toBodilessEntity();
    }

    public void actualizarCategoria(Long id, CategoriaForm datos, String token) {
        api.put().uri("/api/categorias/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(token))
                .body(datos).retrieve().toBodilessEntity();
    }

    public void eliminarCategoria(Long id, String token) {
        api.delete().uri("/api/categorias/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(token))
                .retrieve().toBodilessEntity();
    }

    // ---- Ejemplares ----

    public List<Ejemplar> ejemplares(Long libroId, String token) {
        return lista("/api/libros/" + libroId + "/ejemplares", token,
                new ParameterizedTypeReference<List<Ejemplar>>() { });
    }

    public void crearEjemplar(Long libroId, EjemplarForm datos, String token) {
        api.post().uri("/api/libros/{id}/ejemplares", libroId).header(HttpHeaders.AUTHORIZATION, bearer(token))
                .body(datos).retrieve().toBodilessEntity();
    }

    public void actualizarEjemplar(Long libroId, Long id, EjemplarForm datos, String token) {
        api.put().uri("/api/libros/{libro}/ejemplares/{id}", libroId, id)
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .body(datos).retrieve().toBodilessEntity();
    }

    public void eliminarEjemplar(Long libroId, Long id, String token) {
        api.delete().uri("/api/libros/{libro}/ejemplares/{id}", libroId, id)
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .retrieve().toBodilessEntity();
    }

    // ---- Lectores ----

    public List<Lector> lectores(String token) {
        return lista("/api/lectores", token, new ParameterizedTypeReference<List<Lector>>() { });
    }

    public Lector lector(Long id, String token) {
        return api.get().uri("/api/lectores/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(token))
                .retrieve().body(Lector.class);
    }

    public void crearLector(LectorForm datos, String token) {
        api.post().uri("/api/lectores").header(HttpHeaders.AUTHORIZATION, bearer(token))
                .body(datos).retrieve().toBodilessEntity();
    }

    public void actualizarLector(Long id, LectorForm datos, String token) {
        api.put().uri("/api/lectores/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(token))
                .body(datos).retrieve().toBodilessEntity();
    }

    public void eliminarLector(Long id, String token) {
        api.delete().uri("/api/lectores/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(token))
                .retrieve().toBodilessEntity();
    }

    // ---- Préstamos ----

    public List<Prestamo> prestamos(String token) {
        return lista("/api/prestamos", token, new ParameterizedTypeReference<List<Prestamo>>() { });
    }

    public void prestar(NuevoPrestamo datos, String token) {
        api.post().uri("/api/prestamos")
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .body(datos).retrieve().toBodilessEntity();
    }

    public void devolver(Long id, String token) {
        api.put().uri("/api/prestamos/{id}/devolucion", id)
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .retrieve().toBodilessEntity();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private <T> List<T> lista(String ruta, String token, ParameterizedTypeReference<List<T>> tipo) {
        return api.get().uri(ruta)
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .retrieve().body(tipo);
    }
}

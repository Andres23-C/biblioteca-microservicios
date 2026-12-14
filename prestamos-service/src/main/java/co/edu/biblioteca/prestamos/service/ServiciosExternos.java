package co.edu.biblioteca.prestamos.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

/** Consultas a usuarios-service y catalogo-service reenviando el token. */
@Component
public class ServiciosExternos {

    public record Libro(Long id, long disponibles) { }

    private final RestClient usuarios;
    private final RestClient catalogo;

    public ServiciosExternos(@Value("${app.usuarios-url}") String usuariosUrl,
            @Value("${app.catalogo-url}") String catalogoUrl) {
        this.usuarios = RestClient.builder().baseUrl(usuariosUrl).build();
        this.catalogo = RestClient.builder().baseUrl(catalogoUrl).build();
    }

    public void validarLector(Long id, String token) {
        consultar(usuarios, "/api/lectores/{id}", id, token, Object.class, "El lector no existe");
    }

    public Libro obtenerLibro(Long id, String token) {
        return consultar(catalogo, "/api/libros/{id}", id, token, Libro.class, "El libro no existe");
    }

    private <T> T consultar(RestClient cliente, String ruta, Long id, String token, Class<T> tipo,
            String noExiste) {
        try {
            return cliente.get().uri(ruta, id)
                    .header(HttpHeaders.AUTHORIZATION, token)
                    .retrieve().body(tipo);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, noExiste);
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new ResponseStatusException(e.getStatusCode(), "No tiene permiso para esta operación");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Un servicio no responde, intente de nuevo");
        }
    }
}

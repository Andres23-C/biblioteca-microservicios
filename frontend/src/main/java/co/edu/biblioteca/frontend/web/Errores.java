package co.edu.biblioteca.frontend.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@ControllerAdvice
public class Errores {

    /** Token vencido: se vuelve a iniciar sesión. */
    @ExceptionHandler(HttpClientErrorException.Unauthorized.class)
    String sesionVencida(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }

    /** Recurso inexistente o sin permiso: se vuelve al inicio. */
    @ExceptionHandler({HttpClientErrorException.NotFound.class, HttpClientErrorException.Forbidden.class})
    String noDisponible() {
        return "redirect:/";
    }

    @ExceptionHandler({HttpServerErrorException.class, ResourceAccessException.class})
    String servicioCaido() {
        return "no-disponible";
    }
}

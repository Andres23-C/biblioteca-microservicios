package co.edu.biblioteca.frontend.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.client.HttpClientErrorException;

/** Utilidades compartidas por los controladores: sesión, roles y mensajes de error. */
final class Acceso {
    private Acceso() { }

    static String token(HttpSession sesion) {
        return (String) sesion.getAttribute("token");
    }

    static boolean esPersonal(HttpSession sesion) {
        var rol = String.valueOf(sesion.getAttribute("rol"));
        return rol.endsWith("ADMIN") || rol.endsWith("BIBLIOTECARIO");
    }

    /** Devuelve la redirección si no hay sesión o no es personal; null si puede continuar. */
    static String exigirPersonal(HttpSession sesion) {
        if (token(sesion) == null) return "redirect:/login";
        if (!esPersonal(sesion)) return "redirect:/";
        return null;
    }

    static String detalle(HttpClientErrorException e) {
        var cuerpo = e.getResponseBodyAs(Problema.class);
        return cuerpo != null && cuerpo.detail() != null ? cuerpo.detail() : "No se pudo completar la operación";
    }

    record Problema(String detail) { }
}

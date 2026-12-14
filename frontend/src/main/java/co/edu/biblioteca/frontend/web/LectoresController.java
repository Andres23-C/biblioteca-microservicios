package co.edu.biblioteca.frontend.web;

import static co.edu.biblioteca.frontend.web.Acceso.*;

import co.edu.biblioteca.frontend.dto.LectorForm;
import co.edu.biblioteca.frontend.service.ApiClient;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Lectores (estudiantes y profesores), servicio de usuarios. */
@Controller
public class LectoresController {
    private final ApiClient api;

    public LectoresController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/lectores")
    public String lectores(HttpSession sesion, Model model) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        model.addAttribute("lectores", api.lectores(token(sesion)));
        return "lectores";
    }

    @GetMapping("/lectores/nuevo")
    public String nuevo(HttpSession sesion) {
        var redireccion = exigirPersonal(sesion);
        return redireccion != null ? redireccion : "lector-form";
    }

    @GetMapping("/lectores/{id}/editar")
    public String editar(@PathVariable Long id, HttpSession sesion, Model model) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        model.addAttribute("lector", api.lector(id, token(sesion)));
        return "lector-form";
    }

    @PostMapping("/lectores")
    public String crear(@RequestParam String nombre, @RequestParam String documento,
            @RequestParam String email, @RequestParam String tipo,
            HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            api.crearLector(new LectorForm(nombre.trim(), documento.trim(), email.trim(), tipo), token(sesion));
            mensajes.addFlashAttribute("ok", "Lector agregado");
            return "redirect:/lectores";
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
            return "redirect:/lectores/nuevo";
        }
    }

    @PostMapping("/lectores/{id}/editar")
    public String actualizar(@PathVariable Long id, @RequestParam String nombre, @RequestParam String documento,
            @RequestParam String email, @RequestParam String tipo,
            HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            api.actualizarLector(id, new LectorForm(nombre.trim(), documento.trim(), email.trim(), tipo),
                    token(sesion));
            mensajes.addFlashAttribute("ok", "Lector actualizado");
            return "redirect:/lectores";
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
            return "redirect:/lectores/" + id + "/editar";
        }
    }

    @PostMapping("/lectores/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            boolean enUso = api.prestamos(token(sesion)).stream()
                    .anyMatch(p -> p.lectorId().equals(id) && p.fechaDevolucion() == null);
            if (enUso) {
                mensajes.addFlashAttribute("error", "No se puede eliminar: el lector tiene libros sin devolver");
            } else {
                api.eliminarLector(id, token(sesion));
                mensajes.addFlashAttribute("ok", "Lector eliminado");
            }
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
        }
        return "redirect:/lectores";
    }
}

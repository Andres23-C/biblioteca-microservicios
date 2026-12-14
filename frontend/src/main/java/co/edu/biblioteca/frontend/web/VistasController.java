package co.edu.biblioteca.frontend.web;

import co.edu.biblioteca.frontend.dto.*;
import co.edu.biblioteca.frontend.service.ApiClient;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class VistasController {
    private final ApiClient api;

    public VistasController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/login")
    public String formularioLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
            HttpServletRequest request, Model model) {
        try {
            var sesion = api.login(email, password);
            var http = request.getSession();
            request.changeSessionId();
            http.setAttribute("token", sesion.token());
            http.setAttribute("rol", sesion.rol());
            return "redirect:/";
        } catch (HttpClientErrorException e) {
            model.addAttribute("error", "Correo o contraseña incorrectos");
            return "login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/")
    public String inicio(HttpSession sesion, Model model) {
        if (token(sesion) == null) return "redirect:/login";
        var libros = api.librosConDisponibilidad(token(sesion));
        model.addAttribute("totalLibros", libros.size());
        model.addAttribute("totalDisponibles", libros.stream().mapToLong(LibroVista::disponibles).sum());
        if (esPersonal(sesion)) {
            var hoy = LocalDate.now();
            var activos = api.prestamos(token(sesion)).stream()
                    .filter(p -> p.fechaDevolucion() == null).toList();
            model.addAttribute("prestamosActivos", activos.size());
            model.addAttribute("prestamosVencidos", activos.stream()
                    .filter(p -> p.fechaLimite() != null && p.fechaLimite().isBefore(hoy)).count());
        }
        return "inicio";
    }

    @GetMapping("/prestamos")
    public String prestamos(HttpSession sesion, Model model) {
        if (token(sesion) == null) return "redirect:/login";
        if (!esPersonal(sesion)) return "redirect:/";
        var token = token(sesion);
        model.addAttribute("prestamos", api.prestamos(token));
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("libros", api.libros(token).stream()
                .collect(Collectors.toMap(Libro::id, Libro::titulo)));
        model.addAttribute("lectores", api.lectores(token).stream()
                .collect(Collectors.toMap(Lector::id, Lector::nombre)));
        return "prestamos";
    }

    @GetMapping("/prestamos/nuevo")
    public String formularioPrestamo(HttpSession sesion, Model model) {
        if (token(sesion) == null) return "redirect:/login";
        if (!esPersonal(sesion)) return "redirect:/";
        model.addAttribute("libros", api.librosConDisponibilidad(token(sesion)));
        model.addAttribute("lectores", api.lectores(token(sesion)));
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("limite", LocalDate.now().plusDays(15));
        return "prestamo-form";
    }

    @PostMapping("/prestamos")
    public String prestar(@RequestParam Long lectorId, @RequestParam Long libroId,
            @RequestParam String fechaSalida, @RequestParam String fechaLimite,
            HttpSession sesion, RedirectAttributes mensajes) {
        if (token(sesion) == null) return "redirect:/login";
        try {
            api.prestar(new NuevoPrestamo(lectorId, libroId, LocalDate.parse(fechaSalida),
                    LocalDate.parse(fechaLimite)), token(sesion));
            mensajes.addFlashAttribute("ok", "Préstamo registrado");
            return "redirect:/prestamos";
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
            return "redirect:/prestamos/nuevo";
        }
    }

    @PostMapping("/prestamos/{id}/devolver")
    public String devolver(@PathVariable Long id, HttpSession sesion, RedirectAttributes mensajes) {
        if (token(sesion) == null) return "redirect:/login";
        try {
            api.devolver(id, token(sesion));
            mensajes.addFlashAttribute("ok", "Devolución registrada");
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
        }
        return "redirect:/prestamos";
    }

    private static String token(HttpSession sesion) {
        return (String) sesion.getAttribute("token");
    }

    private static boolean esPersonal(HttpSession sesion) {
        var rol = String.valueOf(sesion.getAttribute("rol"));
        return rol.endsWith("ADMIN") || rol.endsWith("BIBLIOTECARIO");
    }

    private static String detalle(HttpClientErrorException e) {
        var cuerpo = e.getResponseBodyAs(Problema.class);
        return cuerpo != null && cuerpo.detail() != null ? cuerpo.detail() : "No se pudo completar la operación";
    }

    private record Problema(String detail) { }
}

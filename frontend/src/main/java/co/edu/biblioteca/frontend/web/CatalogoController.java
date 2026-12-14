package co.edu.biblioteca.frontend.web;

import static co.edu.biblioteca.frontend.web.Acceso.*;

import co.edu.biblioteca.frontend.dto.*;
import co.edu.biblioteca.frontend.service.ApiClient;
import jakarta.servlet.http.HttpSession;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Libros, ejemplares y categorías (catálogo). */
@Controller
public class CatalogoController {
    private final ApiClient api;

    public CatalogoController(ApiClient api) {
        this.api = api;
    }

    // ---------------- Libros ----------------

    @GetMapping("/libros")
    public String libros(HttpSession sesion, Model model) {
        if (token(sesion) == null) return "redirect:/login";
        model.addAttribute("libros", api.librosConDisponibilidad(token(sesion)));
        model.addAttribute("personal", esPersonal(sesion));
        return "libros";
    }

    @GetMapping("/libros/nuevo")
    public String nuevoLibro(HttpSession sesion, Model model) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        model.addAttribute("categorias", api.categorias(token(sesion)));
        return "libro-form";
    }

    @GetMapping("/libros/{id}/editar")
    public String editarLibro(@PathVariable Long id, HttpSession sesion, Model model) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        model.addAttribute("libro", api.libro(id, token(sesion)));
        model.addAttribute("categorias", api.categorias(token(sesion)));
        return "libro-form";
    }

    @PostMapping("/libros")
    public String crearLibro(@RequestParam String titulo, @RequestParam String autor,
            @RequestParam Long categoriaId, @RequestParam(defaultValue = "1") int cantidad,
            HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            var libro = api.crearLibro(new LibroForm(titulo.trim(), autor.trim(), categoriaId), token(sesion));
            int n = Math.max(0, Math.min(cantidad, 50));
            for (int i = 1; i <= n; i++) {
                api.crearEjemplar(libro.id(), new EjemplarForm(codigo(libro.id(), i), "DISPONIBLE"), token(sesion));
            }
            mensajes.addFlashAttribute("ok", "Libro agregado con " + n + " ejemplar(es)");
            return "redirect:/libros";
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
            return "redirect:/libros/nuevo";
        }
    }

    @PostMapping("/libros/{id}/editar")
    public String actualizarLibro(@PathVariable Long id, @RequestParam String titulo, @RequestParam String autor,
            @RequestParam Long categoriaId, HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            api.actualizarLibro(id, new LibroForm(titulo.trim(), autor.trim(), categoriaId), token(sesion));
            mensajes.addFlashAttribute("ok", "Libro actualizado");
            return "redirect:/libros";
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
            return "redirect:/libros/" + id + "/editar";
        }
    }

    @PostMapping("/libros/{id}/eliminar")
    public String eliminarLibro(@PathVariable Long id, HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            boolean enUso = api.prestamos(token(sesion)).stream()
                    .anyMatch(p -> p.libroId().equals(id) && p.fechaDevolucion() == null);
            if (enUso) {
                mensajes.addFlashAttribute("error", "No se puede eliminar: el libro tiene préstamos sin devolver");
            } else {
                api.eliminarLibro(id, token(sesion));
                mensajes.addFlashAttribute("ok", "Libro eliminado");
            }
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
        }
        return "redirect:/libros";
    }

    // ---------------- Ejemplares ----------------

    @GetMapping("/libros/{id}/ejemplares")
    public String ejemplares(@PathVariable Long id, HttpSession sesion, Model model) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        var token = token(sesion);
        var ejemplares = api.ejemplares(id, token);
        long prestados = api.prestamos(token).stream()
                .filter(p -> p.libroId().equals(id) && p.fechaDevolucion() == null).count();
        model.addAttribute("libro", api.libro(id, token));
        model.addAttribute("ejemplares", ejemplares);
        model.addAttribute("prestados", prestados);
        return "ejemplares";
    }

    /** Agrega "cantidad" ejemplares nuevos con códigos automáticos (L003-3, L003-4...). */
    @PostMapping("/libros/{id}/ejemplares")
    public String agregarEjemplares(@PathVariable Long id, @RequestParam(defaultValue = "1") int cantidad,
            HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            var usados = api.ejemplares(id, token(sesion)).stream()
                    .map(Ejemplar::codigo).collect(Collectors.toCollection(HashSet::new));
            int pendientes = Math.max(1, Math.min(cantidad, 50));
            int numero = 1;
            for (int agregados = 0; agregados < pendientes; numero++) {
                var codigo = codigo(id, numero);
                if (usados.contains(codigo)) continue;
                api.crearEjemplar(id, new EjemplarForm(codigo, "DISPONIBLE"), token(sesion));
                agregados++;
            }
            mensajes.addFlashAttribute("ok", pendientes + " ejemplar(es) agregado(s)");
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
        }
        return "redirect:/libros/" + id + "/ejemplares";
    }

    @PostMapping("/libros/{id}/ejemplares/{ejemplarId}/editar")
    public String actualizarEjemplar(@PathVariable Long id, @PathVariable Long ejemplarId,
            @RequestParam String codigo, @RequestParam String estado,
            HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            api.actualizarEjemplar(id, ejemplarId, new EjemplarForm(codigo, estado), token(sesion));
            mensajes.addFlashAttribute("ok", "Ejemplar actualizado");
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
        }
        return "redirect:/libros/" + id + "/ejemplares";
    }

    @PostMapping("/libros/{id}/ejemplares/{ejemplarId}/eliminar")
    public String eliminarEjemplar(@PathVariable Long id, @PathVariable Long ejemplarId,
            HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            api.eliminarEjemplar(id, ejemplarId, token(sesion));
            mensajes.addFlashAttribute("ok", "Ejemplar eliminado");
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
        }
        return "redirect:/libros/" + id + "/ejemplares";
    }

    // ---------------- Categorías ----------------

    @GetMapping("/categorias")
    public String categorias(HttpSession sesion, Model model) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        var token = token(sesion);
        Map<Long, Long> conteo = api.libros(token).stream()
                .collect(Collectors.groupingBy(Libro::categoriaId, Collectors.counting()));
        model.addAttribute("categorias", api.categorias(token));
        model.addAttribute("conteo", conteo);
        return "categorias";
    }

    @GetMapping("/categorias/{id}/editar")
    public String editarCategoria(@PathVariable Long id, HttpSession sesion, Model model) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        model.addAttribute("categoria", api.categoria(id, token(sesion)));
        return "categoria-form";
    }

    @PostMapping("/categorias")
    public String crearCategoria(@RequestParam String nombre, HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            api.crearCategoria(new CategoriaForm(nombre.trim()), token(sesion));
            mensajes.addFlashAttribute("ok", "Categoría agregada");
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
        }
        return "redirect:/categorias";
    }

    @PostMapping("/categorias/{id}/editar")
    public String actualizarCategoria(@PathVariable Long id, @RequestParam String nombre,
            HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            api.actualizarCategoria(id, new CategoriaForm(nombre.trim()), token(sesion));
            mensajes.addFlashAttribute("ok", "Categoría actualizada");
            return "redirect:/categorias";
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
            return "redirect:/categorias/" + id + "/editar";
        }
    }

    @PostMapping("/categorias/{id}/eliminar")
    public String eliminarCategoria(@PathVariable Long id, HttpSession sesion, RedirectAttributes mensajes) {
        var redireccion = exigirPersonal(sesion);
        if (redireccion != null) return redireccion;
        try {
            api.eliminarCategoria(id, token(sesion));
            mensajes.addFlashAttribute("ok", "Categoría eliminada");
        } catch (HttpClientErrorException.Unauthorized e) {
            throw e;
        } catch (HttpClientErrorException.Conflict e) {
            mensajes.addFlashAttribute("error", "No se puede eliminar: hay libros en esta categoría");
        } catch (HttpClientErrorException e) {
            mensajes.addFlashAttribute("error", detalle(e));
        }
        return "redirect:/categorias";
    }

    private static String codigo(Long libroId, int numero) {
        return String.format("L%03d-%d", libroId, numero);
    }
}

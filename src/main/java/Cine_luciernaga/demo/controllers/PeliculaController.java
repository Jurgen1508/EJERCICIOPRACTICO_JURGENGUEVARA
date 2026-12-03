package Cine_luciernaga.demo.controllers;

import Cine_luciernaga.demo.domain.Pelicula;
import Cine_luciernaga.demo.service.PeliculaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/peliculas")
public class PeliculaController {

    private final PeliculaService peliculaService;

    public PeliculaController(PeliculaService peliculaService) {
        this.peliculaService = peliculaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("peliculas", peliculaService.listarPeliculas());
        return "admin/peliculas/listado";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("pelicula", new Pelicula());
        model.addAttribute("soloLectura", false);
        return "admin/peliculas/formulario";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable("id") Long id,
            Model model, RedirectAttributes avisos) {
        return abrirFormulario(id, true, model, avisos);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id,
            Model model, RedirectAttributes avisos) {
        return abrirFormulario(id, false, model, avisos);
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("pelicula") Pelicula pelicula,
            Model model, RedirectAttributes avisos) {

        if (textoInvalido(pelicula.getTitulo(), 150)
                || textoInvalido(pelicula.getGenero(), 80)
                || textoInvalido(pelicula.getSinopsis(), 1000)
                || pelicula.getDuracionMin() == null
                || pelicula.getDuracionMin() < 1
                || pelicula.getDuracionMin() > 65535) {
            model.addAttribute("error",
                    "Completá los campos y verificá la duración y los límites de texto.");
            model.addAttribute("soloLectura", false);
            return "admin/peliculas/formulario";
        }

        try {
            peliculaService.guardarPelicula(pelicula);
            avisos.addFlashAttribute("confirmacion", "Película guardada.");
        } catch (IllegalArgumentException e) {
            avisos.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/peliculas";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable("id") Long id, RedirectAttributes avisos) {
        try {
            peliculaService.desactivarPelicula(id);
            avisos.addFlashAttribute("confirmacion", "Película desactivada.");
        } catch (IllegalArgumentException e) {
            avisos.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/peliculas";
    }

    private String abrirFormulario(Long id, boolean soloLectura,
            Model model, RedirectAttributes avisos) {
        var pelicula = peliculaService.consultarPelicula(id);

        if (pelicula.isEmpty()) {
            avisos.addFlashAttribute("error", "No se encontró la película solicitada.");
            return "redirect:/admin/peliculas";
        }

        model.addAttribute("pelicula", pelicula.get());
        model.addAttribute("soloLectura", soloLectura);
        return "admin/peliculas/formulario";
    }

    private boolean textoInvalido(String texto, int longitudMaxima) {
        return texto == null || texto.isBlank() || texto.length() > longitudMaxima;
    }
}
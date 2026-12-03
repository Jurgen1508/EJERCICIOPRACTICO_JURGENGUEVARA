package Cine_luciernaga.demo.controllers;

import Cine_luciernaga.demo.domain.Funcion;
import Cine_luciernaga.demo.service.FuncionService;
import Cine_luciernaga.demo.service.PeliculaService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/funciones")
public class FuncionController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;

    public FuncionController(FuncionService funcionService,
            PeliculaService peliculaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("funciones", funcionService.listarFunciones());
        return "admin/funciones/listado";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("funcion", new Funcion());
        prepararFormulario(model, null, null, false);
        return "admin/funciones/formulario";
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
    public String guardar(@ModelAttribute("funcion") Funcion funcion,
            BindingResult resultado,
            @RequestParam(name = "funcionId", required = false) Long funcionId,
            @RequestParam(name = "peliculaId", required = false) Long peliculaId,
            Model model, RedirectAttributes avisos) {

        if (resultado.hasErrors() || peliculaId == null || datosInvalidos(funcion)) {
            model.addAttribute("error", "Revisá la película, la sala, la fecha, el precio y la capacidad.");
            prepararFormulario(model, funcionId, peliculaId, false);
            return "admin/funciones/formulario";
        }

        try {
            funcion.setSala(funcion.getSala().strip());
            funcionService.guardarFuncion(funcionId, peliculaId, funcion);
            avisos.addFlashAttribute("confirmacion", "Función guardada.");
            return "redirect:/admin/funciones";
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error",
                    "No se pudo guardar. Verificá si ya hay una función en esa sala, fecha y hora.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }

        prepararFormulario(model, funcionId, peliculaId, false);
        return "admin/funciones/formulario";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable("id") Long id, RedirectAttributes avisos) {
        try {
            funcionService.desactivarFuncion(id);
            avisos.addFlashAttribute("confirmacion", "Función desactivada.");
        } catch (IllegalArgumentException e) {
            avisos.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/funciones";
    }

    private String abrirFormulario(Long id, boolean soloLectura,
            Model model, RedirectAttributes avisos) {
        var funcionEncontrada = funcionService.consultarFuncion(id);

        if (funcionEncontrada.isEmpty()) {
            avisos.addFlashAttribute("error", "No se encontró la función solicitada.");
            return "redirect:/admin/funciones";
        }

        Funcion funcion = funcionEncontrada.get();
        model.addAttribute("funcion", funcion);
        prepararFormulario(model, id, funcion.getPelicula().getId(), soloLectura);
        return "admin/funciones/formulario";
    }

    private void prepararFormulario(Model model, Long funcionId,
            Long peliculaId, boolean soloLectura) {
        model.addAttribute("peliculas", peliculaService.listarPeliculas());
        model.addAttribute("funcionId", funcionId);
        model.addAttribute("peliculaId", peliculaId);
        model.addAttribute("soloLectura", soloLectura);
    }

    private boolean datosInvalidos(Funcion funcion) {
        String sala = funcion.getSala();
        BigDecimal precio = funcion.getPrecio();
        Integer capacidad = funcion.getCapacidad();

        return sala == null || sala.isBlank() || sala.strip().length() > 50
                || funcion.getFechaHora() == null
                || precio == null || precio.signum() < 0
                || precio.scale() > 2
                || precio.compareTo(new BigDecimal("99999999.99")) > 0
                || capacidad == null || capacidad < 1 || capacidad > 65535;
    }
}
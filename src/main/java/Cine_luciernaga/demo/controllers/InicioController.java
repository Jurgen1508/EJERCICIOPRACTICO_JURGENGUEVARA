package Cine_luciernaga.demo.controllers;

import Cine_luciernaga.demo.domain.Funcion;
import Cine_luciernaga.demo.service.CarteleraService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpServletRequest;
@Controller
public class InicioController {

    private final CarteleraService carteleraService;

    public InicioController(CarteleraService carteleraService) {
        this.carteleraService = carteleraService;
    }

    @GetMapping("/")
    public String mostrarInicio() {
        return "index";
    }

    @GetMapping("/cartelera")
    public String mostrarCartelera(
            @RequestParam(name = "desde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(name = "hasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(name = "genero", required = false) String genero,
            @RequestParam(name = "titulo", required = false) String titulo,
           HttpServletRequest solicitud, Model model) {

        List<Funcion> funciones;

        if (desde != null || hasta != null) {
            if (desde == null || hasta == null || desde.isAfter(hasta)) {
                model.addAttribute("error",
                        "Ingresá ambas fechas. La fecha inicial debe ser anterior o igual a la final.");
                funciones = List.of();
            } else {
                funciones = carteleraService.filtrarPorFechas(desde, hasta);
            }
        } else if (genero != null && !genero.isBlank()) {
            funciones = carteleraService.filtrarPorGenero(genero);
        } else if (titulo != null && !titulo.isBlank()) {
            funciones = carteleraService.filtrarPorTitulo(titulo);
        } else {
            funciones = carteleraService.listarFuncionesFuturas();
        }

        model.addAttribute("funciones", funciones);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("genero", genero);
        model.addAttribute("titulo", titulo);
        model.addAttribute("puedeVerReservas", solicitud.isUserInRole("USUARIO"));
        return "cartelera";
    }

    @GetMapping("/admin")
    public String mostrarPanelAdministrativo() {
        return "admin/panel";
    }
}
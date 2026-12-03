package Cine_luciernaga.demo.controllers;

import Cine_luciernaga.demo.service.ReservaService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public String mostrarMisReservas(Principal principal, Model model) {
        var reservas = reservaService.listarMisReservas(principal.getName());
        model.addAttribute("reservas", reservas);
        return "reservas/listado";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelarReserva(@PathVariable("id") Long id,
            Principal principal, RedirectAttributes avisos) {
        try {
            reservaService.cancelarReserva(id, principal.getName());
            avisos.addFlashAttribute("confirmacion", "Reserva cancelada.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            avisos.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/reservas";
    }
}
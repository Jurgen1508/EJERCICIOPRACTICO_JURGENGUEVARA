package Cine_luciernaga.demo.service;

import Cine_luciernaga.demo.domain.Reserva;
import java.util.List;

public interface ReservaService {

    List<Reserva> listarMisReservas(String email);
    void cancelarReserva(Long reservaId, String email);
}
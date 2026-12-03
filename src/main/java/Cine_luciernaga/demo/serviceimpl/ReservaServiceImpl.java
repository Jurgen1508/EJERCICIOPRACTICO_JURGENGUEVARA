package Cine_luciernaga.demo.serviceimpl;

import Cine_luciernaga.demo.domain.Reserva;
import Cine_luciernaga.demo.repository.ReservaRepository;
import Cine_luciernaga.demo.service.ReservaService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;

    public ReservaServiceImpl(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarMisReservas(String email) {
        return reservaRepository.findByUsuarioEmailOrderByFechaCreacionDesc(email);
    }

    @Override
    @Transactional
    public void cancelarReserva(Long reservaId, String email) {
        Reserva reserva = reservaRepository.findByIdAndUsuarioEmail(reservaId, email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró una reserva propia con ese número."));

        if (!"CONFIRMADA".equals(reserva.getEstado())) {
            throw new IllegalStateException("Solo podés cancelar reservas confirmadas.");
        }

        if (!reserva.getFuncion().getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("La función ya empezó o ya pasó.");
        }

        reserva.setEstado("CANCELADA");
        reservaRepository.save(reserva);
    }
}
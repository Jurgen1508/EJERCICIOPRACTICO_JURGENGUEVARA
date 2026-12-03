package Cine_luciernaga.demo.serviceimpl;

import Cine_luciernaga.demo.domain.Funcion;
import Cine_luciernaga.demo.repository.FuncionRepository;
import Cine_luciernaga.demo.service.CarteleraService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CarteleraServiceImpl implements CarteleraService {

    private final FuncionRepository funcionRepository;

    public CarteleraServiceImpl(FuncionRepository funcionRepository) {
        this.funcionRepository = funcionRepository;
    }

    @Override
    public List<Funcion> listarFuncionesFuturas() {
        return funcionRepository
                .findByActivaTrueAndPeliculaActivaTrueAndFechaHoraAfterOrderByFechaHoraAsc(
                        LocalDateTime.now());
    }

    @Override
    public List<Funcion> filtrarPorFechas(LocalDate desde, LocalDate hasta) {
        return funcionRepository.buscarPorFechas(
                LocalDateTime.now(), desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    @Override
    public List<Funcion> filtrarPorGenero(String genero) {
        return funcionRepository.buscarPorGenero(LocalDateTime.now(), genero.strip());
    }

    @Override
    public List<Funcion> filtrarPorTitulo(String titulo) {
        return funcionRepository.buscarPorTitulo(LocalDateTime.now(), titulo.strip());
    }
}
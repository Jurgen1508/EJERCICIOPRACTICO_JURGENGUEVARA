package Cine_luciernaga.demo.serviceimpl;

import Cine_luciernaga.demo.domain.Funcion;
import Cine_luciernaga.demo.repository.FuncionRepository;
import Cine_luciernaga.demo.repository.PeliculaRepository;
import Cine_luciernaga.demo.service.FuncionService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FuncionServiceImpl implements FuncionService {

    private final FuncionRepository funcionRepository;
    private final PeliculaRepository peliculaRepository;

    public FuncionServiceImpl(FuncionRepository funcionRepository,
            PeliculaRepository peliculaRepository) {
        this.funcionRepository = funcionRepository;
        this.peliculaRepository = peliculaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> listarFunciones() {
        return funcionRepository.findAllByOrderByFechaHoraAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Funcion> consultarFuncion(Long id) {
        return funcionRepository.findById(id);
    }

    @Override
    @Transactional
    public void guardarFuncion(Long id, Long peliculaId, Funcion datos) {
        var pelicula = peliculaRepository.findById(peliculaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la película seleccionada."));

        Funcion funcion = id == null ? new Funcion() : buscarFuncionExistente(id);

        funcion.setPelicula(pelicula);
        funcion.setSala(datos.getSala());
        funcion.setFechaHora(datos.getFechaHora());
        funcion.setPrecio(datos.getPrecio());
        funcion.setCapacidad(datos.getCapacidad());

        funcionRepository.save(funcion);
    }

    @Override
    @Transactional
    public void desactivarFuncion(Long id) {
        Funcion funcion = buscarFuncionExistente(id);
        funcion.setActiva(false);
        funcionRepository.save(funcion);
    }

    private Funcion buscarFuncionExistente(Long id) {
        return funcionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la función solicitada."));
    }
}
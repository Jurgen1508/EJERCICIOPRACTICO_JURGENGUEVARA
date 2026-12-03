package Cine_luciernaga.demo.serviceimpl;

import Cine_luciernaga.demo.domain.Pelicula;
import Cine_luciernaga.demo.repository.PeliculaRepository;
import Cine_luciernaga.demo.service.PeliculaService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PeliculaServiceImpl implements PeliculaService {

    private final PeliculaRepository peliculaRepository;

    public PeliculaServiceImpl(PeliculaRepository peliculaRepository) {
        this.peliculaRepository = peliculaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listarPeliculas() {
        return peliculaRepository.findAllByOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Pelicula> consultarPelicula(Long id) {
        return peliculaRepository.findById(id);
    }

    @Override
    @Transactional
    public void guardarPelicula(Pelicula datos) {
        Pelicula pelicula;

        if (datos.getId() == null) {
            pelicula = new Pelicula();
        } else {
            pelicula = buscarPeliculaExistente(datos.getId());
        }

        pelicula.setTitulo(datos.getTitulo());
        pelicula.setGenero(datos.getGenero());
        pelicula.setDuracionMin(datos.getDuracionMin());
        pelicula.setSinopsis(datos.getSinopsis());
        peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional
    public void desactivarPelicula(Long id) {
        Pelicula pelicula = buscarPeliculaExistente(id);
        pelicula.setActiva(false);
        peliculaRepository.save(pelicula);
    }

    private Pelicula buscarPeliculaExistente(Long id) {
        return peliculaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la película solicitada."));
    }
}
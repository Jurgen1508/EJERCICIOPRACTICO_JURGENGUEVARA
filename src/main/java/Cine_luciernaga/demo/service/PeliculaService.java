package Cine_luciernaga.demo.service;

import Cine_luciernaga.demo.domain.Pelicula;
import java.util.List;
import java.util.Optional;

public interface PeliculaService {

    List<Pelicula> listarPeliculas();

    Optional<Pelicula> consultarPelicula(Long id);

    void guardarPelicula(Pelicula datos);

    void desactivarPelicula(Long id);
}
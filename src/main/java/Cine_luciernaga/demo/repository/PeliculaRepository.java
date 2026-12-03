package Cine_luciernaga.demo.repository;

import Cine_luciernaga.demo.domain.Pelicula;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {

    List<Pelicula> findAllByOrderByTituloAsc();
}
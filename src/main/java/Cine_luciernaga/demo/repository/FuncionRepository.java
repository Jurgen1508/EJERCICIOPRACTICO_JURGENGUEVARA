package Cine_luciernaga.demo.repository;

import Cine_luciernaga.demo.domain.Funcion;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FuncionRepository extends JpaRepository<Funcion, Long> {

    List<Funcion> findByActivaTrueAndPeliculaActivaTrueAndFechaHoraAfterOrderByFechaHoraAsc(
            LocalDateTime ahora);

    @Query("""
            SELECT f FROM Funcion f
            WHERE f.activa = true AND f.pelicula.activa = true
              AND f.fechaHora > :ahora
              AND f.fechaHora >= :desde AND f.fechaHora < :hasta
            ORDER BY f.fechaHora ASC
            """)
    List<Funcion> buscarPorFechas(
            @Param("ahora") LocalDateTime ahora,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta);

    @Query("""
            SELECT f FROM Funcion f
            WHERE f.activa = true AND f.pelicula.activa = true
              AND f.fechaHora > :ahora
              AND LOWER(f.pelicula.genero) = LOWER(:genero)
            ORDER BY f.fechaHora ASC
            """)
    List<Funcion> buscarPorGenero(
            @Param("ahora") LocalDateTime ahora,
            @Param("genero") String genero);

    @Query("""
            SELECT f FROM Funcion f
            WHERE f.activa = true AND f.pelicula.activa = true
              AND f.fechaHora > :ahora
              AND LOWER(f.pelicula.titulo) LIKE CONCAT('%', LOWER(:texto), '%')
            ORDER BY f.fechaHora ASC
            """)
    List<Funcion> buscarPorTitulo(
            @Param("ahora") LocalDateTime ahora,
            @Param("texto") String texto);
    List<Funcion> findAllByOrderByFechaHoraAsc();
}
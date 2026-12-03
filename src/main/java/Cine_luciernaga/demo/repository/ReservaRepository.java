package Cine_luciernaga.demo.repository;

import Cine_luciernaga.demo.domain.Reserva;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuarioEmailOrderByFechaCreacionDesc(String email);

    Optional<Reserva> findByIdAndUsuarioEmail(Long id, String email);

    @Query("""
            SELECT COALESCE(SUM(r.cantidad), 0)
            FROM Reserva r
            WHERE r.funcion.id = :funcionId
              AND r.estado = 'CONFIRMADA'
            """)
    long sumarEntradasConfirmadas(@Param("funcionId") Long funcionId);
}
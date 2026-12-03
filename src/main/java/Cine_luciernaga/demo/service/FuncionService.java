package Cine_luciernaga.demo.service;

import Cine_luciernaga.demo.domain.Funcion;
import java.util.List;
import java.util.Optional;

public interface FuncionService {

    List<Funcion> listarFunciones();

    Optional<Funcion> consultarFuncion(Long id);

    void guardarFuncion(Long id, Long peliculaId, Funcion datos);

    void desactivarFuncion(Long id);
}
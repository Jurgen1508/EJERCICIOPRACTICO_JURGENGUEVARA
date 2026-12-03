package Cine_luciernaga.demo.service;

import Cine_luciernaga.demo.domain.Funcion;
import java.time.LocalDate;
import java.util.List;

public interface CarteleraService {

    List<Funcion> listarFuncionesFuturas();

    List<Funcion> filtrarPorFechas(LocalDate desde, LocalDate hasta);

    List<Funcion> filtrarPorGenero(String genero);

    List<Funcion> filtrarPorTitulo(String titulo);
}
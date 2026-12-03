package com.acero.dawi.service;

import java.util.List;

import com.acero.dawi.dto.LibroRequest;
import com.acero.dawi.dto.ReservaRequest;
import com.acero.dawi.entity.Libro;

public interface LibroService {

    List<Libro> listarLibros();

    Libro buscarLibro(Integer id);

    Libro registrarLibro(LibroRequest request);

    Libro actualizarLibro(Integer id, LibroRequest request);

    void eliminarLibro(Integer id);

    Libro reservarLibro(Integer id, ReservaRequest request);
}

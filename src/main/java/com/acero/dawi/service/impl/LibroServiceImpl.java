package com.acero.dawi.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.acero.dawi.dto.LibroRequest;
import com.acero.dawi.dto.ReservaRequest;
import com.acero.dawi.entity.Libro;
import com.acero.dawi.exception.DuplicateIsbnException;
import com.acero.dawi.exception.InsufficientStockException;
import com.acero.dawi.exception.ResourceNotFoundException;
import com.acero.dawi.exception.StockUnavailableException;
import com.acero.dawi.repository.LibroRepository;
import com.acero.dawi.service.LibroService;

@Service
@Transactional
public class LibroServiceImpl implements LibroService {

    private final LibroRepository libroRepository;

    public LibroServiceImpl(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Libro> listarLibros() {
        return libroRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Libro buscarLibro(Integer id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontro el libro con ID: " + id));
    }

    @Override
    public Libro registrarLibro(LibroRequest request) {

        if (libroRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateIsbnException(
                    "El ISBN ya se encuentra registrado");
        }

        Libro libro = new Libro();
        libro.setTitulo(request.getTitulo());
        libro.setAutor(request.getAutor());
        libro.setIsbn(request.getIsbn());
        libro.setStock(request.getStock());

        return libroRepository.save(libro);
    }

    @Override
    public Libro actualizarLibro(Integer id, LibroRequest request) {

        Libro libro = buscarLibro(id);

        if (libroRepository.existsByIsbnAndIdNot(
                request.getIsbn(), id)) {
            throw new DuplicateIsbnException(
                    "El ISBN pertenece a otro libro");
        }

        libro.setTitulo(request.getTitulo());
        libro.setAutor(request.getAutor());
        libro.setIsbn(request.getIsbn());
        libro.setStock(request.getStock());

        return libroRepository.save(libro);
    }

    @Override
    public void eliminarLibro(Integer id) {

        Libro libro = buscarLibro(id);

        libroRepository.delete(libro);
    }

    @Override
    public Libro reservarLibro(Integer id, ReservaRequest request) {

        Libro libro = buscarLibro(id);

        if (libro.getStock() == 0) {
            throw new StockUnavailableException(
                    "El libro no tiene stock disponible");
        }

        if (request.getCantidad() > libro.getStock()) {
            throw new InsufficientStockException(
                    "La cantidad solicitada supera el stock disponible");
        }

        libro.setStock(libro.getStock() - request.getCantidad());

        return libroRepository.save(libro);
    }
}

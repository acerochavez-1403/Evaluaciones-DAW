package com.acero.dawi.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.acero.dawi.dto.LibroRequest;
import com.acero.dawi.dto.ReservaRequest;
import com.acero.dawi.entity.Libro;
import com.acero.dawi.service.LibroService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    // ---------------------- Listar todos los libros ----------------------
    @GetMapping
    public ResponseEntity<List<Libro>> listarLibros() {
        return ResponseEntity.ok(libroService.listarLibros());
    }

    // ---------------------- Buscar libro por ID ----------------------
    @GetMapping("/{id}")
    public ResponseEntity<Libro> buscarLibro(
            @PathVariable Integer id) {

        return ResponseEntity.ok(libroService.buscarLibro(id));
    }

    // ---------------------- Registrar un libro ----------------------
    @PostMapping
    public ResponseEntity<Libro> registrarLibro(
            @Valid @RequestBody LibroRequest request) {

        Libro libro = libroService.registrarLibro(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(libro);
    }

    // ---------------------- Actualizar un libro ----------------------
    @PutMapping("/{id}")
    public ResponseEntity<Libro> actualizarLibro(
            @PathVariable Integer id,
            @Valid @RequestBody LibroRequest request) {

        Libro libro = libroService.actualizarLibro(id, request);

        return ResponseEntity.ok(libro);
    }

    // ---------------------- Eliminar un libro ----------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarLibro(
            @PathVariable Integer id) {

        libroService.eliminarLibro(id);

        return ResponseEntity.noContent().build();
    }

    // ---------------------- Reservar ejemplares ----------------------
    @PostMapping("/{id}/reservas")
    public ResponseEntity<Libro> reservarLibro(
            @PathVariable Integer id,
            @Valid @RequestBody ReservaRequest request) {

        Libro libro = libroService.reservarLibro(id, request);

        return ResponseEntity.ok(libro);
    }
}

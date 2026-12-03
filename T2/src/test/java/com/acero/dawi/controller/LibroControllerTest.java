package com.acero.dawi.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.acero.dawi.dto.LibroRequest;
import com.acero.dawi.dto.ReservaRequest;
import com.acero.dawi.entity.Libro;
import com.acero.dawi.service.LibroService;

@ExtendWith(MockitoExtension.class)
class LibroControllerTest {

    @Mock
    private LibroService libroService;

    @InjectMocks
    private LibroController libroController;

    // Crear un libro para utilizarlo en las pruebas
    private Libro crearLibro() {
        Libro libro = new Libro();
        libro.setId(1);
        libro.setTitulo("Clean Code");
        libro.setAutor("Robert C. Martin");
        libro.setIsbn("9780132350884");
        libro.setStock(10);
        return libro;
    }

    // 1. Probar el listado de libros
    @Test
    void listarLibros_debeRetornarListaDeLibros() {

        Libro libro = crearLibro();

        when(libroService.listarLibros())
                .thenReturn(List.of(libro));

        ResponseEntity<List<Libro>> response =
                libroController.listarLibros();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertSame(libro, response.getBody().get(0));

        verify(libroService).listarLibros();
    }

    // 2. Probar la búsqueda de un libro
    @Test
    void buscarLibro_debeRetornarLibroExistente() {

        Libro libro = crearLibro();

        when(libroService.buscarLibro(1))
                .thenReturn(libro);

        ResponseEntity<Libro> response =
                libroController.buscarLibro(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(libro, response.getBody());

        verify(libroService).buscarLibro(1);
    }

    // 3. Probar el registro de un libro
    @Test
    void registrarLibro_debeRetornarCreated() {

        LibroRequest request = new LibroRequest();
        request.setTitulo("Clean Code");
        request.setAutor("Robert C. Martin");
        request.setIsbn("9780132350884");
        request.setStock(10);

        Libro libro = crearLibro();

        when(libroService.registrarLibro(request))
                .thenReturn(libro);

        ResponseEntity<Libro> response =
                libroController.registrarLibro(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(libro, response.getBody());

        verify(libroService).registrarLibro(request);
    }

    // 4. Probar la actualización de un libro
    @Test
    void actualizarLibro_debeRetornarLibroActualizado() {

        LibroRequest request = new LibroRequest();
        request.setTitulo("Clean Code - Edicion especial");
        request.setAutor("Robert C. Martin");
        request.setIsbn("9780132350884");
        request.setStock(8);

        Libro libro = crearLibro();
        libro.setTitulo("Clean Code - Edicion especial");
        libro.setStock(8);

        when(libroService.actualizarLibro(1, request))
                .thenReturn(libro);

        ResponseEntity<Libro> response =
                libroController.actualizarLibro(1, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(libro, response.getBody());

        verify(libroService).actualizarLibro(1, request);
    }

    // 5. Probar la eliminación de un libro
    @Test
    void eliminarLibro_debeRetornarNoContent() {

        doNothing().when(libroService).eliminarLibro(1);

        ResponseEntity<Void> response =
                libroController.eliminarLibro(1);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(libroService).eliminarLibro(1);
    }

    // 6. Probar la reserva de ejemplares
    @Test
    void reservarLibro_debeRetornarStockActualizado() {

        ReservaRequest request = new ReservaRequest();
        request.setCantidad(3);

        Libro libro = crearLibro();
        libro.setStock(7);

        when(libroService.reservarLibro(1, request))
                .thenReturn(libro);

        ResponseEntity<Libro> response =
                libroController.reservarLibro(1, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(7, response.getBody().getStock());

        verify(libroService).reservarLibro(1, request);
    }
}

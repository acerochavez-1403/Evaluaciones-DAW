package com.acero.dawi.service.impl;

import com.acero.dawi.dto.LibroRequest;
import com.acero.dawi.dto.ReservaRequest;
import com.acero.dawi.entity.Libro;
import com.acero.dawi.exception.DuplicateIsbnException;
import com.acero.dawi.exception.InsufficientStockException;
import com.acero.dawi.exception.ResourceNotFoundException;
import com.acero.dawi.exception.StockUnavailableException;
import com.acero.dawi.repository.LibroRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroServiceImplTest {

    @Mock
    private LibroRepository libroRepository;

    @InjectMocks
    private LibroServiceImpl libroService;

    // Crear un libro para utilizarlo en las pruebas
    private Libro crearLibro(Integer id, String titulo,
                             String autor, String isbn, Integer stock) {

        Libro libro = new Libro();
        libro.setId(id);
        libro.setTitulo(titulo);
        libro.setAutor(autor);
        libro.setIsbn(isbn);
        libro.setStock(stock);

        return libro;
    }

    // Crear una solicitud de registro o actualización
    private LibroRequest crearRequest(String titulo,
                                      String autor,
                                      String isbn,
                                      Integer stock) {

        LibroRequest request = new LibroRequest();
        request.setTitulo(titulo);
        request.setAutor(autor);
        request.setIsbn(isbn);
        request.setStock(stock);

        return request;
    }

    // Crear una solicitud de reserva
    private ReservaRequest crearReserva(Integer cantidad) {
        ReservaRequest request = new ReservaRequest();
        request.setCantidad(cantidad);
        return request;
    }

    @Test
    void listarLibros_debeRetornarListaDeLibros() {

        List<Libro> libros = List.of(
                crearLibro(1, "Clean Code",
                        "Robert C. Martin", "9780132350884", 10)
        );

        when(libroRepository.findAll()).thenReturn(libros);

        List<Libro> resultado = libroService.listarLibros();

        assertEquals(1, resultado.size());
        assertEquals("Clean Code", resultado.get(0).getTitulo());

        verify(libroRepository).findAll();
    }

    @Test
    void buscarLibro_debeRetornarLibroExistente() {

        Libro libro = crearLibro(1, "Clean Code",
                "Robert C. Martin", "9780132350884", 10);

        when(libroRepository.findById(1))
                .thenReturn(Optional.of(libro));

        Libro resultado = libroService.buscarLibro(1);

        assertNotNull(resultado);
        assertEquals("Clean Code", resultado.getTitulo());
        assertEquals(1, resultado.getId());
    }

    @Test
    void buscarLibro_debeLanzarExcepcionSiNoExiste() {

        when(libroRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> libroService.buscarLibro(99));
    }

    @Test
    void registrarLibro_debeGuardarLibroCorrectamente() {

        LibroRequest request = crearRequest(
                "El principito",
                "Antoine de Saint-Exupery",
                "9780156012195",
                5
        );

        when(libroRepository.existsByIsbn(request.getIsbn()))
                .thenReturn(false);

        when(libroRepository.save(any(Libro.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Libro resultado = libroService.registrarLibro(request);

        assertNotNull(resultado);
        assertEquals("El principito", resultado.getTitulo());
        assertEquals("Antoine de Saint-Exupery", resultado.getAutor());
        assertEquals("9780156012195", resultado.getIsbn());
        assertEquals(5, resultado.getStock());

        verify(libroRepository).save(any(Libro.class));
    }

    @Test
    void registrarLibro_debeLanzarExcepcionSiIsbnEstaDuplicado() {

        LibroRequest request = crearRequest(
                "El principito",
                "Antoine de Saint-Exupery",
                "9780156012195",
                5
        );

        when(libroRepository.existsByIsbn(request.getIsbn()))
                .thenReturn(true);

        assertThrows(DuplicateIsbnException.class,
                () -> libroService.registrarLibro(request));

        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void actualizarLibro_debeModificarLibroCorrectamente() {

        Libro libro = crearLibro(1, "Clean Code",
                "Robert C. Martin", "9780132350884", 10);

        LibroRequest request = crearRequest(
                "Clean Code - Edicion especial",
                "Robert C. Martin",
                "9780132350884",
                8
        );

        when(libroRepository.findById(1))
                .thenReturn(Optional.of(libro));

        when(libroRepository.existsByIsbnAndIdNot(
                request.getIsbn(), 1))
                .thenReturn(false);

        when(libroRepository.save(any(Libro.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Libro resultado = libroService.actualizarLibro(1, request);

        assertEquals("Clean Code - Edicion especial",
                resultado.getTitulo());
        assertEquals(8, resultado.getStock());

        verify(libroRepository).save(libro);
    }

    @Test
    void actualizarLibro_debeLanzarExcepcionSiIsbnPerteneceAOtroLibro() {

        Libro libro = crearLibro(1, "Clean Code",
                "Robert C. Martin", "9780132350884", 10);

        LibroRequest request = crearRequest(
                "Clean Code actualizado",
                "Robert C. Martin",
                "9780156012195",
                8
        );

        when(libroRepository.findById(1))
                .thenReturn(Optional.of(libro));

        when(libroRepository.existsByIsbnAndIdNot(
                request.getIsbn(), 1))
                .thenReturn(true);

        assertThrows(DuplicateIsbnException.class,
                () -> libroService.actualizarLibro(1, request));

        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void eliminarLibro_debeEliminarLibroExistente() {

        Libro libro = crearLibro(1, "Clean Code",
                "Robert C. Martin", "9780132350884", 10);

        when(libroRepository.findById(1))
                .thenReturn(Optional.of(libro));

        assertDoesNotThrow(() -> libroService.eliminarLibro(1));

        verify(libroRepository).delete(libro);
    }

    @Test
    void reservarLibro_debeDescontarStockCorrectamente() {

        Libro libro = crearLibro(1, "Clean Code",
                "Robert C. Martin", "9780132350884", 10);

        ReservaRequest request = crearReserva(3);

        when(libroRepository.findById(1))
                .thenReturn(Optional.of(libro));

        when(libroRepository.save(any(Libro.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Libro resultado = libroService.reservarLibro(1, request);

        assertEquals(7, resultado.getStock());

        verify(libroRepository).save(libro);
    }

    @Test
    void reservarLibro_debeLanzarExcepcionSiNoHayStock() {

        Libro libro = crearLibro(1, "Clean Code",
                "Robert C. Martin", "9780132350884", 0);

        ReservaRequest request = crearReserva(1);

        when(libroRepository.findById(1))
                .thenReturn(Optional.of(libro));

        assertThrows(StockUnavailableException.class,
                () -> libroService.reservarLibro(1, request));

        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void reservarLibro_debeLanzarExcepcionSiCantidadSuperaStock() {

        Libro libro = crearLibro(1, "Clean Code",
                "Robert C. Martin", "9780132350884", 2);

        ReservaRequest request = crearReserva(5);

        when(libroRepository.findById(1))
                .thenReturn(Optional.of(libro));

        assertThrows(InsufficientStockException.class,
                () -> libroService.reservarLibro(1, request));

        verify(libroRepository, never()).save(any(Libro.class));
    }
}

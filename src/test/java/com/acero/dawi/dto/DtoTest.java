package com.acero.dawi.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

class DtoTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void configurarValidador() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void cerrarValidador() {
        factory.close();
    }

    // 1. Probar ErrorResponse
    @Test
    void errorResponse_debeGuardarSusDatosCorrectamente() {

        ErrorResponse error = new ErrorResponse(
                404,
                "Not Found",
                "Libro no encontrado",
                "/api/libros/1"
        );

        assertNotNull(error.getTimestamp());
        assertEquals(404, error.getStatus());
        assertEquals("Not Found", error.getError());
        assertEquals("Libro no encontrado", error.getMessage());
        assertEquals("/api/libros/1", error.getPath());
    }

    // 2. Probar los getters y setters de LibroRequest
    @Test
    void libroRequest_debeGuardarSusDatosCorrectamente() {

        LibroRequest request = new LibroRequest();

        request.setTitulo("Clean Code");
        request.setAutor("Robert C. Martin");
        request.setIsbn("9780132350884");
        request.setStock(10);

        assertEquals("Clean Code", request.getTitulo());
        assertEquals("Robert C. Martin", request.getAutor());
        assertEquals("9780132350884", request.getIsbn());
        assertEquals(10, request.getStock());
    }

    // 3. Probar los getters y setters de ReservaRequest
    @Test
    void reservaRequest_debeGuardarLaCantidadCorrectamente() {

        ReservaRequest request = new ReservaRequest();

        request.setCantidad(3);

        assertEquals(3, request.getCantidad());
    }

    // 4. Validar un registro de libro correcto
    @Test
    void libroRequest_debeAceptarDatosValidos() {

        LibroRequest request = new LibroRequest();

        request.setTitulo("Clean Code");
        request.setAutor("Robert C. Martin");
        request.setIsbn("9780132350884");
        request.setStock(10);

        Set<ConstraintViolation<LibroRequest>> errores =
                validator.validate(request);

        assertTrue(errores.isEmpty());
    }

    // 5. Validar un registro de libro incorrecto
    @Test
    void libroRequest_debeRechazarDatosInvalidos() {

        LibroRequest request = new LibroRequest();

        request.setTitulo("");
        request.setAutor("");
        request.setIsbn("12345");
        request.setStock(-1);

        Set<ConstraintViolation<LibroRequest>> errores =
                validator.validate(request);

        assertFalse(errores.isEmpty());
        assertEquals(4, errores.size());
    }

    // 6. Validar una cantidad de reserva incorrecta
    @Test
    void reservaRequest_debeRechazarCantidadCero() {

        ReservaRequest request = new ReservaRequest();

        request.setCantidad(0);

        Set<ConstraintViolation<ReservaRequest>> errores =
                validator.validate(request);

        assertFalse(errores.isEmpty());
        assertEquals(1, errores.size());
    }
}

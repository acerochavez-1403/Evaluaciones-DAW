package com.acero.dawi.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.acero.dawi.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {


    // ----------------------- AQUÍ SE ESTABLECE EL CÓDIGO HTTP 404 -----------------------
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        return crearRespuesta(
                HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }


    // ----------------------- AQUÍ SE ESTABLECE EL CÓDIGO HTTP 409 -----------------------
    @ExceptionHandler(DuplicateIsbnException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateIsbn(
            DuplicateIsbnException ex,
            HttpServletRequest request) {

        return crearRespuesta(
                HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(StockUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleStockUnavailable(
            StockUnavailableException ex,
            HttpServletRequest request) {

        return crearRespuesta(
                HttpStatus.CONFLICT, ex.getMessage(), request);
    }


    // ----------------------- AQUÍ SE ESTABLECE EL CÓDIGO HTTP 422 -----------------------
    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientStock(
            InsufficientStockException ex,
            HttpServletRequest request) {

        return crearRespuesta(
        		HttpStatus.UNPROCESSABLE_CONTENT,
                ex.getMessage(), request);
    }


    // ----------------------- AQUÍ SE ESTABLECE EL CÓDIGO HTTP 400 -----------------------
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Datos de entrada invalidos");

        return crearRespuesta(
                HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return crearRespuesta(
                HttpStatus.BAD_REQUEST,
                "El formato JSON enviado es incorrecto",
                request);
    }


    // ----------------------- AQUÍ SE ESTABLECE EL CÓDIGO HTTP 500 ----------------------- 
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception ex,
            HttpServletRequest request) {

        return crearRespuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor",
                request);
    }

    private ResponseEntity<ErrorResponse> crearRespuesta(
            HttpStatus status,
            String message,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI());

        return ResponseEntity.status(status).body(response);
    }
}

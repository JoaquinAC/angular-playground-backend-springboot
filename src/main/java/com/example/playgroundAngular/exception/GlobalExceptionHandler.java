package com.example.playgroundAngular.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<?> handleUserAlreadyExists(UserAlreadyExistsException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<?> handleUserNotFound(UserNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<?> handleInvalidCredentials(InvalidCredentialsException ex) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception ex) {

        ex.printStackTrace(); // 👈 esto es clave

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getClass().getName() + " - " + ex.getMessage()
        );
    }

    // Este metodo se ejecuta automáticamente cuando falla una validación
    // hecha con anotaciones como @NotBlank, @Email, @Size, etc.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {

        // Creamos un Map donde guardaremos:
        // clave = nombre del campo
        // valor = mensaje de error
        Map<String, String> errors = new HashMap<>();

        // ex.getBindingResult() contiene todos los errores de validación
        // getFieldErrors() obtiene solo los errores asociados a campos específicos
        ex.getBindingResult().getFieldErrors().forEach(error ->
                // error.getField() → nombre del atributo (ej: "email")
                // error.getDefaultMessage() → mensaje definido en la anotación
                errors.put(error.getField(), error.getDefaultMessage())
        );

        // Retornamos el mapa con los errores y un HTTP 400 (Bad Request)
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    // Metodo auxiliar para construir una respuesta de error estandarizada
    // Lo puedes usar para excepciones personalizadas como:
    // UserNotFoundException, BadCredentialsException, etc.
    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {

        // Creamos un cuerpo de respuesta estructurado
        Map<String, Object> body = Map.of(
                "timestamp", LocalDateTime.now(),        // Momento exacto del error
                "status", status.value(),                // Código HTTP (ej: 404)
                "error", status.getReasonPhrase(),       // Texto del estado (ej: "Not Found")
                "message", message                       // Mensaje personalizado que tú envías
        );

        // Retornamos la respuesta con el status correspondiente
        return new ResponseEntity<>(body, status);
    }


}
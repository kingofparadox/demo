package com.example.demo.error;


import com.example.demo.shared.sharedError.ErrorResponseDto;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        ErrorResponseDto body = ErrorResponseDto.withFields(
                HttpStatus.BAD_REQUEST.value(),
                "VALIDACION_DTO",
                "Hay errores en los datos enviados",
                fieldErrors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidCredentials(InvalidCredentialsException ex) {
        ErrorResponseDto body = ErrorResponseDto.of(
                HttpStatus.UNAUTHORIZED.value(),
                "CREDENCIALES_INVALIDAS",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    // 2. Recurso no encontrado (404)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(ResourceNotFoundException ex) {
        ErrorResponseDto body = ErrorResponseDto.of(
                HttpStatus.NOT_FOUND.value(),
                "NO_ENCONTRADO",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    // 3a. Violaciones de constraints en BD (unique, not null, FK, etc.)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDto> handleDataIntegrity(DataIntegrityViolationException ex) {
        ErrorResponseDto body = ErrorResponseDto.of(
                HttpStatus.CONFLICT.value(),
                "ERROR_INTEGRIDAD_BD",
                "Conflicto con los datos en base de datos (posible registro duplicado o referencia inválida)"
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    // 3b. Otros errores de acceso a BD (conexión, SQL, etc.)
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponseDto> handleDataAccess(DataAccessException ex) {
        ErrorResponseDto body = ErrorResponseDto.of(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "ERROR_BD",
                "Error al comunicarse con la base de datos"
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    // 4. Error interno no controlado (500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneric(Exception ex) {
        ErrorResponseDto body = ErrorResponseDto.of(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "ERROR_INTERNO",
                "Ocurrió un error inesperado en el servidor"
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalState(IllegalStateException ex) {
        ErrorResponseDto body = ErrorResponseDto.of(
                HttpStatus.CONFLICT.value(),
                "ESTADO_INVALIDO",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
public ResponseEntity<ErrorResponseDto> handleIllegalArgument(IllegalArgumentException ex) {
    ErrorResponseDto body = ErrorResponseDto.of(
            HttpStatus.BAD_REQUEST.value(),
            "ARGUMENTO_INVALIDO",
            ex.getMessage()
    );
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
}
}
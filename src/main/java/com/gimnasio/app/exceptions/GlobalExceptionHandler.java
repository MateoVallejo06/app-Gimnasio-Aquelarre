package com.gimnasio.app.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice//centraliza el manejo de errores de los controllers,  traduce con metodos @exceptionhandler los erroes a codigo http y payloads claros
public class GlobalExceptionHandler {

    // 404 - Cuando no se encuentra un socio
    @ExceptionHandler(ResourceNotFoundException.class)//mapea excepciones a metodos handler
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {// response entity es un dto generico que y su parametro define el tipo de dato del body de la respeusta http y encapsula el codigo de estado y los headers
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(//map of es un mapa inmutable para rcrear rapido mapas
                "timestamp", LocalDateTime.now(),
                "status", 404,
                "error", ex.getMessage()
        ));
    }

    // 400 - Cuando fallan las validaciones (@NotBlank, @NotNull, @PositiveOrZero, etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> erroresPorCampo = new HashMap<>();
        ex.getBindingResult().getFieldErrors()//getbindingresult lee los errores de los campos cuadno falla @valid o @validated en el cuerpo de una peticion
                .forEach(err -> erroresPorCampo.put(err.getField(), err.getDefaultMessage()));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 400,
                "error", "Datos inválidos",
                "detalles", erroresPorCampo
        ));
    }

    // 400 - Cuando el JSON está mal armado o envían un Enum inválido (ej: "TARJETA")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 400,
                "error", "El formato del JSON o alguno de los valores enviados no es válido"
        ));
    }

}

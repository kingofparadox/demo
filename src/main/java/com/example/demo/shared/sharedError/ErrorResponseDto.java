package com.example.demo.shared.sharedError;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponseDto(
    int status,
        String error,
        String mensaje,
        LocalDateTime timestamp,
        Map<String, String> errores

) {
    public static ErrorResponseDto of(int status, String error, String mensaje) {
        return new ErrorResponseDto(status, error, mensaje, LocalDateTime.now(), null);
    }

    public static ErrorResponseDto withFields(int status, String error, String mensaje, Map<String, String> errores) {
        return new ErrorResponseDto(status, error, mensaje, LocalDateTime.now(), errores);
    }
}

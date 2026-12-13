package com.mucraft.controlador;

import com.mucraft.modelo.dto.ApiErrorResponse;
import com.mucraft.servicio.AutenticacionException;
import com.mucraft.servicio.NegocioException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador global de excepciones REST para garantizar respuestas JSON consistentes.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AutenticacionException.class)
    public ResponseEntity<ApiErrorResponse> manejarAutenticacion(
            AutenticacionException ex,
            HttpServletRequest request) {
        return construirRespuesta(ex.getStatus(), ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ApiErrorResponse> manejarNegocio(
            NegocioException ex,
            HttpServletRequest request) {
        return construirRespuesta(ex.getStatus(), ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> manejarAccesoDenegado(
            AccessDeniedException ex,
            HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.FORBIDDEN,
                "Acceso denegado. No cuenta con permisos suficientes.",
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> manejarValidaciones(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        Map<String, String> erroresCampos = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            erroresCampos.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "Datos de entrada inválidos. Revise los campos obligatorios.",
                request.getRequestURI(),
                erroresCampos
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> manejarJsonInvalido(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "El formato de la solicitud JSON es inválido.",
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> manejarErrorInesperado(
            Exception ex,
            HttpServletRequest request) {
        return construirRespuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error interno en el servidor. Intente nuevamente.",
                request.getRequestURI(),
                null
        );
    }

    private ResponseEntity<ApiErrorResponse> construirRespuesta(
            HttpStatus status,
            String message,
            String path,
            Map<String, String> fieldErrors) {
        ApiErrorResponse body = new ApiErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                LocalDateTime.now(),
                fieldErrors
        );
        return ResponseEntity.status(status).body(body);
    }
}

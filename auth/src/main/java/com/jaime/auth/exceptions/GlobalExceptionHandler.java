package com.jaime.auth.exceptions;

import com.jaime.commons.exceptions.EntidadRelacionadaException;
import com.jaime.commons.exceptions.ServicioNoDisponibleException;
import feign.RetryableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // 404: El recurso no existe
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail handleNoEncontrado(RecursoNoEncontradoException e) {
        log.warn("No encontrado: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 400: El cliente mandó un dato inválido
    @ExceptionHandler(DatoInvalidoException.class)
    public ProblemDetail handleDatoInvalido(DatoInvalidoException e) {
        log.warn("Dato inválido: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 409: Regla de negocio violada
    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail handleConflicto(ConflictoException e) {
        log.warn("Conflicto: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, e.getMessage());
    }

    // 409: Relación existente entre registros
    @ExceptionHandler(EntidadRelacionadaException.class)
    public ProblemDetail handleEntidadRelacionada(EntidadRelacionadaException e) {
        log.warn("Relación encontrada: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, e.getMessage());
    }

    // 409: Restricción de base de datos
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegridad(DataIntegrityViolationException e) {
        log.warn("Integridad de datos: {}",
                e.getMostSpecificCause().getMessage());

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "La operación viola una restricción de datos (duplicado o registro en uso).");
    }

    // 503: Servicio remoto no disponible
    @ExceptionHandler({
            ServicioNoDisponibleException.class,
            RetryableException.class
    })
    public ProblemDetail handleServicioNoDisponible(Exception e) {
        log.error("Servicio remoto no disponible", e);

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Un servicio requerido no está disponible. Intente más tarde.");
    }

    // 401: Credenciales incorrectas
    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleCredenciales(BadCredentialsException e) {
        log.warn("Login fallido: {}", e.getMessage());

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Credenciales inválidas");
    }

    // 404: Usuario no encontrado
    @ExceptionHandler(UsernameNotFoundException.class)
    public ProblemDetail handleUsernameNotFoundException(
            UsernameNotFoundException e) {

        log.warn("Usuario no encontrado: {}", e.getMessage());

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, e.getMessage());
    }

    // ---------- Validaciones ----------

    // 400: Falló @Valid en @RequestBody
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        List<String> errores = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Los datos enviados no son válidos.");

        pd.setProperty("errores", errores);

        return handleExceptionInternal(e, pd, headers, status, request);
    }

    // Validación de @Positive, @Min, etc.
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException e,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        List<String> errores = e.getAllErrors()
                .stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .toList();

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                status,
                "Uno o más parámetros no son válidos.");

        pd.setProperty("errores", errores);

        return handleExceptionInternal(e, pd, headers, status, request);
    }

    // ---------- Red de seguridad ----------

    // 500: Cualquier error no previsto
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneral(Exception e) {
        log.error("Error interno", e);

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor. Contacte al administrador.");
    }
}
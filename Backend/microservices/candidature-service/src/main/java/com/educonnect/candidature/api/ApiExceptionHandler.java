package com.educonnect.candidature.api;

import com.educonnect.candidature.feign.RemoteServiceUnavailableException;
import com.educonnect.candidature.metier.ApplicationConflictException;
import com.educonnect.candidature.metier.ApplicationNotFoundException;
import com.educonnect.candidature.metier.InvalidApplicationException;
import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler({ApplicationNotFoundException.class, FeignException.NotFound.class})
    public ResponseEntity<Map<String, String>> notFound(Exception exception) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(ApplicationConflictException.class)
    public ResponseEntity<Map<String, String>> conflict(ApplicationConflictException exception) {
        return response(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler({InvalidApplicationException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<Map<String, String>> badRequest(Exception exception) {
        return response(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, String>> badGateway(DecodeException exception) {
        return response(HttpStatus.BAD_GATEWAY, "Réponse JSON distante invalide.");
    }

    @ExceptionHandler({
            RemoteServiceUnavailableException.class,
            RetryableException.class,
            FeignException.class
    })
    public ResponseEntity<Map<String, String>> serviceUnavailable(Exception exception) {
        return response(HttpStatus.SERVICE_UNAVAILABLE, "Un service distant est indisponible.");
    }

    private ResponseEntity<Map<String, String>> response(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}

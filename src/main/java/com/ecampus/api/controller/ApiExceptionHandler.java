package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.ErreurApi;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErreurApi> nonTrouve(Exception exception, HttpServletRequest requete) {
        return erreur(HttpStatus.NOT_FOUND, exception.getMessage(), requete);
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ErreurApi> requeteInvalide(Exception exception, HttpServletRequest requete) {
        String message = exception.getMessage();
        if (exception instanceof MethodArgumentNotValidException validation
            && !validation.getBindingResult().getFieldErrors().isEmpty()) {
            var erreurChamp = validation.getBindingResult().getFieldErrors().get(0);
            message = erreurChamp.getField() + " " + erreurChamp.getDefaultMessage();
        }
        return erreur(HttpStatus.BAD_REQUEST, message, requete);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurApi> conflit(Exception exception, HttpServletRequest requete) {
        return erreur(HttpStatus.CONFLICT, "Conflit avec une contrainte de la base de données", requete);
    }

    private ResponseEntity<ErreurApi> erreur(HttpStatus statut, String message, HttpServletRequest requete) {
        ErreurApi corps = new ErreurApi(message, requete.getRequestURI(), LocalDateTime.now());
        return ResponseEntity.status(statut).body(corps);
    }
}

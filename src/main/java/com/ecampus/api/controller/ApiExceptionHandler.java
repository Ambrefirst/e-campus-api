package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.ErreurApi;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.CannotSerializeTransactionException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(CannotSerializeTransactionException.class)
    public ResponseEntity<ErreurApi> transactionConcurrente(Exception exception, HttpServletRequest requete) {
        return erreur(HttpStatus.CONFLICT,
            "A concurrent timetable update was detected. Please try again.",
            requete);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErreurApi> authentificationInvalide(Exception exception, HttpServletRequest requete) {
        return erreur(HttpStatus.UNAUTHORIZED, "Invalid username or password", requete);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurApi> accesRefuse(AccessDeniedException exception, HttpServletRequest requete) {
        return erreur(HttpStatus.FORBIDDEN, "Access denied", requete);
    }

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
            message = "Validation failed for field '" + nomChampApi(erreurChamp.getField()) + "': "
                + erreurChamp.getDefaultMessage();
        }
        return erreur(HttpStatus.BAD_REQUEST, message, requete);
    }

    @ExceptionHandler({DataIntegrityViolationException.class, IllegalStateException.class})
    public ResponseEntity<ErreurApi> conflit(Exception exception, HttpServletRequest requete) {
        String message = exception instanceof IllegalStateException
            ? exception.getMessage()
            : "The request conflicts with a database constraint";
        return erreur(HttpStatus.CONFLICT, message, requete);
    }

    private ResponseEntity<ErreurApi> erreur(HttpStatus statut, String message, HttpServletRequest requete) {
        ErreurApi corps = new ErreurApi(message, requete.getRequestURI(), LocalDateTime.now());
        return ResponseEntity.status(statut).body(corps);
    }

    private String nomChampApi(String nomInterne) {
        return switch (nomInterne) {
            case "prenom" -> "firstName";
            case "nom" -> "lastName";
            case "adresseMail" -> "email";
            case "matieres" -> "subjects";
            case "note" -> "score";
            case "etudiantId" -> "studentId";
            case "enseignantId" -> "teacherId";
            case "matiereId" -> "subjectId";
            case "typeEvaluation" -> "evaluationType";
            case "periode" -> "term";
            case "classeId" -> "classId";
            case "anneeScolaire" -> "academicYear";
            case "salle" -> "room";
            case "jour" -> "day";
            case "heureDebut" -> "startTime";
            case "heureFin" -> "endTime";
            case "identifiant" -> "username";
            case "motDePasse" -> "password";
            case "titre" -> "title";
            case "contenu" -> "content";
            case "publiee" -> "published";
            case "libelle" -> "label";
            case "montant" -> "amount";
            case "devise" -> "currency";
            case "dateEcheance" -> "dueDate";
            case "statut" -> "status";
            case "reponseAdministration" -> "adminResponse";
            default -> nomInterne;
        };
    }
}

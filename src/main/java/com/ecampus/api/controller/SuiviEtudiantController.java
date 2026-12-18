package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.AbsenceReponse;
import com.ecampus.api.dto.ObjetsApi.AbsenceEtudiantRequete;
import com.ecampus.api.dto.ObjetsApi.FraisScolariteReponse;
import com.ecampus.api.dto.ObjetsApi.JustificationAbsenceRequete;
import com.ecampus.api.service.SuiviVieEtudianteService;
import jakarta.validation.Valid;
import java.util.List;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/student-portal", "/api/mon-espace"})
@PreAuthorize("hasRole('STUDENT')")
public class SuiviEtudiantController {
    private final SuiviVieEtudianteService service;

    public SuiviEtudiantController(SuiviVieEtudianteService service) { this.service = service; }

    @GetMapping("/absences")
    public List<AbsenceReponse> absences(Authentication utilisateur) {
        return service.absencesEtudiant(utilisateur.getName());
    }

    @PostMapping("/absences")
    public ResponseEntity<AbsenceReponse> declarerAbsence(
        Authentication utilisateur,
        @Valid @RequestBody AbsenceEtudiantRequete requete
    ) {
        AbsenceReponse reponse = service.declarerAbsenceEtudiant(utilisateur.getName(), requete);
        return ResponseEntity.created(URI.create("/api/student-portal/absences/" + reponse.id()))
            .body(reponse);
    }

    @PatchMapping("/absences/{id}/justification")
    public AbsenceReponse justifier(
        Authentication utilisateur,
        @PathVariable int id,
        @Valid @RequestBody JustificationAbsenceRequete requete
    ) {
        return service.justifierAbsence(utilisateur.getName(), id, requete);
    }

    @GetMapping({"/tuition-fees", "/frais"})
    public List<FraisScolariteReponse> frais(Authentication utilisateur) {
        return service.fraisEtudiant(utilisateur.getName());
    }
}

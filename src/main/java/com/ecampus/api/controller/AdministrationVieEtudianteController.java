package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.*;
import com.ecampus.api.service.SuiviVieEtudianteService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/admin", "/api/administration"})
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class AdministrationVieEtudianteController {
    private final SuiviVieEtudianteService service;

    public AdministrationVieEtudianteController(SuiviVieEtudianteService service) {
        this.service = service;
    }

    @GetMapping("/absences")
    public List<AbsenceReponse> listerAbsences() { return service.listerAbsences(); }

    @PostMapping("/absences")
    public ResponseEntity<AbsenceReponse> declarerAbsence(@Valid @RequestBody AbsenceRequete requete) {
        AbsenceReponse reponse = service.declarerAbsence(requete);
        return ResponseEntity.created(URI.create("/api/admin/absences/" + reponse.id()))
            .body(reponse);
    }

    @PatchMapping("/absences/{id}")
    public AbsenceReponse examinerAbsence(
        @PathVariable int id,
        @Valid @RequestBody ExamenAbsenceRequete requete
    ) {
        return service.examinerAbsence(id, requete);
    }

    @GetMapping({"/tuition-fees", "/frais"})
    public List<FraisScolariteReponse> listerFrais() { return service.listerTousFrais(); }

    @PostMapping({"/tuition-fees", "/frais"})
    public ResponseEntity<FraisScolariteReponse> creerFrais(@Valid @RequestBody FraisScolariteRequete requete) {
        FraisScolariteReponse reponse = service.creerFrais(requete);
        return ResponseEntity.created(URI.create("/api/admin/tuition-fees/" + reponse.id()))
            .body(reponse);
    }

    @PatchMapping({"/tuition-fees/{id}/payment", "/frais/{id}/paiement"})
    public FraisScolariteReponse enregistrerPaiement(@PathVariable int id) {
        return service.enregistrerPaiement(id);
    }

    @DeleteMapping({"/tuition-fees/{id}", "/frais/{id}"})
    public FraisScolariteReponse annulerFrais(@PathVariable int id) {
        return service.annulerFrais(id);
    }
}

package com.ecampus.api.controller;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ecampus.api.dto.ObjetsApi.NoteEnseignantRequete;
import com.ecampus.api.dto.ObjetsApi.HistoriqueNoteReponse;
import com.ecampus.api.dto.ObjetsApi.NoteReponse;
import com.ecampus.api.dto.ObjetsApi.ProfilEnseignantReponse;
import com.ecampus.api.dto.ObjetsApi.SeanceReponse;
import com.ecampus.api.service.CalendrierIcsService;
import com.ecampus.api.service.ServiceScolaire;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/teacher-portal", "/api/mon-espace-enseignant"})
@PreAuthorize("hasRole('TEACHER')")
public class EspaceEnseignantController {
    private final ServiceScolaire service;
    private final CalendrierIcsService calendrier;

    public EspaceEnseignantController(ServiceScolaire service, CalendrierIcsService calendrier) {
        this.service = service;
        this.calendrier = calendrier;
    }

    @GetMapping({"/profile", "/profil"})
    public ProfilEnseignantReponse profil(Authentication utilisateur) {
        return service.profilEnseignant(utilisateur.getName());
    }

    @GetMapping({"/timetable", "/emploi-du-temps"})
    public List<SeanceReponse> emploiDuTemps(Authentication utilisateur) {
        return service.emploiDuTempsEnseignant(utilisateur.getName());
    }

    @GetMapping(value = {"/timetable.ics", "/emploi-du-temps.ics"}, produces = "text/calendar")
    public ResponseEntity<String> exporterEmploiDuTemps(Authentication utilisateur) {
        String fichier = calendrier.generer(
            service.emploiDuTempsEnseignant(utilisateur.getName()), LocalDate.now());
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("text/calendar;charset=UTF-8"))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"timetable.ics\"")
            .body(fichier);
    }

    @GetMapping({"/grades", "/notes"})
    public List<NoteReponse> lister(Authentication utilisateur) {
        return service.notesEnseignant(utilisateur.getName());
    }

    @GetMapping({"/grades/{id}/history", "/notes/{id}/historique"})
    public List<HistoriqueNoteReponse> historique(Authentication utilisateur, @PathVariable int id) {
        return service.historiqueNoteEnseignant(utilisateur.getName(), id);
    }

    @PostMapping({"/grades", "/notes"})
    public ResponseEntity<NoteReponse> saisir(
        Authentication utilisateur,
        @Valid @RequestBody NoteEnseignantRequete requete
    ) {
        NoteReponse reponse = service.creerNoteEnseignant(utilisateur.getName(), requete);
        return ResponseEntity.created(URI.create("/api/teacher-portal/grades/" + reponse.id())).body(reponse);
    }

    @PatchMapping({"/grades/{id}", "/notes/{id}"})
    public NoteReponse corriger(
        Authentication utilisateur,
        @PathVariable int id,
        @Valid @RequestBody NoteCorrigee requete
    ) {
        return service.modifierNoteEnseignant(utilisateur.getName(), id, requete.note());
    }

    public record NoteCorrigee(@JsonProperty("score") @JsonAlias("note")
                               @jakarta.validation.constraints.NotNull
                               @jakarta.validation.constraints.DecimalMin("0.0")
                               @jakarta.validation.constraints.DecimalMax("20.0") BigDecimal note) {}
}

package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.*;
import com.ecampus.api.service.CalendrierIcsService;
import com.ecampus.api.service.EspaceEtudiantService;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/student-portal", "/api/mon-espace"})
@PreAuthorize("hasRole('STUDENT')")
public class EspaceEtudiantController {
    private final EspaceEtudiantService service;
    private final CalendrierIcsService calendrier;

    public EspaceEtudiantController(EspaceEtudiantService service, CalendrierIcsService calendrier) {
        this.service = service;
        this.calendrier = calendrier;
    }

    @GetMapping({"/profile", "/profil"})
    public ProfilEtudiantReponse profil(Authentication utilisateur) {
        return service.profil(utilisateur.getName());
    }

    @GetMapping({"/timetable", "/emploi-du-temps"})
    public List<SeanceReponse> emploiDuTemps(Authentication utilisateur) {
        return service.emploiDuTemps(utilisateur.getName());
    }

    @GetMapping(value = {"/timetable.ics", "/emploi-du-temps.ics"}, produces = "text/calendar")
    public ResponseEntity<String> exporterEmploiDuTemps(Authentication utilisateur) {
        String fichier = calendrier.generer(service.emploiDuTemps(utilisateur.getName()), LocalDate.now());
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("text/calendar;charset=UTF-8"))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"timetable.ics\"")
            .body(fichier);
    }

    @GetMapping({"/document-requests", "/demandes"})
    public List<DemandeDocumentReponse> demandes(Authentication utilisateur) {
        return service.demandes(utilisateur.getName());
    }

    @PostMapping({"/document-requests", "/demandes"})
    public ResponseEntity<DemandeDocumentReponse> creerDemande(
        Authentication utilisateur,
        @Valid @RequestBody DemandeDocumentRequete requete
    ) {
        DemandeDocumentReponse reponse = service.creerDemande(utilisateur.getName(), requete);
        return ResponseEntity.created(URI.create("/api/student-portal/document-requests/" + reponse.id())).body(reponse);
    }

    @DeleteMapping({"/document-requests/{id}", "/demandes/{id}"})
    public ResponseEntity<Void> annulerDemande(
        Authentication utilisateur,
        @PathVariable int id
    ) {
        service.annulerDemande(utilisateur.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/notifications")
    public List<NotificationReponse> notifications(Authentication utilisateur) {
        return service.notifications(utilisateur.getName());
    }

    @PutMapping({"/notifications/{id}/read", "/notifications/{id}/lue"})
    public NotificationReponse marquerNotificationLue(
        Authentication utilisateur,
        @PathVariable int id
    ) {
        return service.marquerNotificationLue(utilisateur.getName(), id);
    }
}

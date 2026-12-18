package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.SeanceReponse;
import com.ecampus.api.dto.ObjetsApi.SeanceRequete;
import com.ecampus.api.service.GestionScolaireService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/timetable", "/api/emploi-du-temps"})
public class EmploiDuTempsController {
    private final GestionScolaireService service;

    public EmploiDuTempsController(GestionScolaireService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'TEACHER', 'STUDENT')")
    public List<SeanceReponse> pourClasse(
        @RequestParam(name = "classId", required = false) Integer classId,
        @RequestParam(name = "classeId", required = false) Integer classeId
    ) {
        Integer id = classId == null ? classeId : classId;
        if (id == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST, "classId is required");
        }
        return service.emploiDuTempsClasse(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<SeanceReponse> creer(@Valid @RequestBody SeanceRequete requete) {
        SeanceReponse reponse = service.creerSeance(requete);
        return ResponseEntity.created(URI.create("/api/timetable/" + reponse.id())).body(reponse);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public SeanceReponse modifier(@PathVariable int id, @Valid @RequestBody SeanceRequete requete) {
        return service.modifierSeance(id, requete);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<Void> supprimer(@PathVariable int id) {
        service.supprimerSeance(id);
        return ResponseEntity.noContent().build();
    }
}

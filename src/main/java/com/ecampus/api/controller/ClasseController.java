package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.AffectationClasseRequete;
import com.ecampus.api.dto.ObjetsApi.ClasseReponse;
import com.ecampus.api.dto.ObjetsApi.ClasseRequete;
import com.ecampus.api.dto.ObjetsApi.EtudiantReponse;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/classes")
public class ClasseController {
    private final GestionScolaireService service;

    public ClasseController(GestionScolaireService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'TEACHER', 'STUDENT')")
    public List<ClasseReponse> lister() { return service.listerClasses(); }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<ClasseReponse> creer(@Valid @RequestBody ClasseRequete requete) {
        ClasseReponse reponse = service.creerClasse(requete);
        return ResponseEntity.created(URI.create("/api/classes/" + reponse.id())).body(reponse);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ClasseReponse remplacer(@PathVariable int id, @Valid @RequestBody ClasseRequete requete) {
        return service.remplacerClasse(id, requete);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<Void> supprimer(@PathVariable int id) {
        service.supprimerClasse(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping({"/students/{etudiantId}", "/etudiants/{etudiantId}"})
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public EtudiantReponse affecterEtudiant(
        @PathVariable int etudiantId,
        @Valid @RequestBody AffectationClasseRequete requete
    ) {
        return service.affecterEtudiant(etudiantId, requete.classeId());
    }
}

package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.EtudiantReponse;
import com.ecampus.api.dto.ObjetsApi.EtudiantRequete;
import com.ecampus.api.service.ServiceScolaire;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {
    private final ServiceScolaire service;
    public EtudiantController(ServiceScolaire service) { this.service = service; }
    @GetMapping public List<EtudiantReponse> lister() { return service.listerEtudiants(); }
    @GetMapping("/{id}") public EtudiantReponse obtenir(@PathVariable int id) { return service.obtenirEtudiant(id); }
    @PostMapping public ResponseEntity<EtudiantReponse> creer(@Valid @RequestBody EtudiantRequete requete) {
        EtudiantReponse reponse = service.creerEtudiant(requete);
        return ResponseEntity.created(URI.create("/api/etudiants/" + reponse.id())).body(reponse);
    }
    @PutMapping("/{id}") public EtudiantReponse remplacer(@PathVariable int id, @Valid @RequestBody EtudiantRequete requete) { return service.remplacerEtudiant(id, requete); }
    @PatchMapping("/{id}") public EtudiantReponse modifierPartiellement(@PathVariable int id, @RequestBody JsonNode patch) { return service.modifierPartiellementEtudiant(id, patch); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> supprimer(@PathVariable int id) { service.supprimerEtudiant(id); return ResponseEntity.noContent().build(); }
}

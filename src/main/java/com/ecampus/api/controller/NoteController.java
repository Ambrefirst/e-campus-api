package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.NoteReponse;
import com.ecampus.api.dto.ObjetsApi.NoteRequete;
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
@RequestMapping("/api/notes")
public class NoteController {
    private final ServiceScolaire service;
    public NoteController(ServiceScolaire service) { this.service = service; }
    @GetMapping public List<NoteReponse> lister() { return service.listerNotes(); }
    @GetMapping("/{id}") public NoteReponse obtenir(@PathVariable int id) { return service.obtenirNote(id); }
    @PostMapping public ResponseEntity<NoteReponse> creer(@Valid @RequestBody NoteRequete requete) {
        NoteReponse reponse = service.creerNote(requete);
        return ResponseEntity.created(URI.create("/api/notes/" + reponse.id())).body(reponse);
    }
    @PutMapping("/{id}") public NoteReponse remplacer(@PathVariable int id, @Valid @RequestBody NoteRequete requete) { return service.remplacerNote(id, requete); }
    @PatchMapping("/{id}") public NoteReponse modifierPartiellement(@PathVariable int id, @RequestBody JsonNode patch) { return service.modifierPartiellementNote(id, patch); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> supprimer(@PathVariable int id) { service.supprimerNote(id); return ResponseEntity.noContent().build(); }
}

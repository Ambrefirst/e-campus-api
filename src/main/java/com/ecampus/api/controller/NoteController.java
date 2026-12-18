package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.NoteReponse;
import com.ecampus.api.dto.ObjetsApi.NoteRequete;
import com.ecampus.api.dto.ObjetsApi.HistoriqueNoteReponse;
import com.ecampus.api.dto.ObjetsApi.PageReponse;
import com.ecampus.api.service.ServiceScolaire;
import tools.jackson.databind.JsonNode;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping({"/api/grades", "/api/notes"})
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class NoteController {
    private final ServiceScolaire service;
    public NoteController(ServiceScolaire service) { this.service = service; }
    @GetMapping public List<NoteReponse> lister() { return service.listerNotes(); }
    @GetMapping("/page") public PageReponse<NoteReponse> listerPage(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "20") int size,
        @RequestParam(name = "taille", required = false) Integer taille,
        @RequestParam(required = false) String q
    ) { return service.listerNotesPage(page, taille == null ? size : taille, q); }
    @GetMapping("/{id}") public NoteReponse obtenir(@PathVariable int id) { return service.obtenirNote(id); }
    @GetMapping({"/{id}/history", "/{id}/historique"})
    public List<HistoriqueNoteReponse> historique(@PathVariable int id) {
        return service.historiqueNote(id);
    }
    @PostMapping @PreAuthorize("hasRole('ADMINISTRATOR')") public ResponseEntity<NoteReponse> creer(@Valid @RequestBody NoteRequete requete) {
        NoteReponse reponse = service.creerNote(requete);
        return ResponseEntity.created(URI.create("/api/grades/" + reponse.id())).body(reponse);
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRATOR')") public NoteReponse remplacer(Authentication utilisateur, @PathVariable int id, @Valid @RequestBody NoteRequete requete) { return service.remplacerNote(id, requete, utilisateur.getName()); }
    @PatchMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRATOR')") public NoteReponse modifierPartiellement(Authentication utilisateur, @PathVariable int id, @RequestBody JsonNode patch) { return service.modifierPartiellementNote(id, patch, utilisateur.getName()); }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRATOR')") public ResponseEntity<Void> supprimer(@PathVariable int id) { service.supprimerNote(id); return ResponseEntity.noContent().build(); }
}

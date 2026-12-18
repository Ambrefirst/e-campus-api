package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.CompteReponse;
import com.ecampus.api.dto.ObjetsApi.CompteRequete;
import com.ecampus.api.dto.ObjetsApi.CompteModificationRequete;
import com.ecampus.api.service.CompteService;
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
@RequestMapping({"/api/accounts", "/api/comptes"})
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class CompteController {
    private final CompteService service;

    public CompteController(CompteService service) {
        this.service = service;
    }

    @GetMapping
    public List<CompteReponse> lister() { return service.lister(); }

    @PostMapping
    public ResponseEntity<CompteReponse> creer(@Valid @RequestBody CompteRequete requete) {
        CompteReponse reponse = service.creer(requete);
        return ResponseEntity.created(URI.create("/api/accounts/" + reponse.id())).body(reponse);
    }

    @PutMapping("/{id}")
    public CompteReponse modifier(
        @PathVariable int id,
        @Valid @RequestBody CompteModificationRequete requete
    ) {
        return service.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable int id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}

package com.ecampus.api.controller;

import com.ecampus.api.dto.ObjetsApi.IdentiteCompteReponse;
import com.ecampus.api.dto.ObjetsApi.ConnexionRequete;
import com.ecampus.api.dto.ObjetsApi.JetonReponse;
import com.ecampus.api.entity.Compte;
import com.ecampus.api.repository.CompteRepository;
import com.ecampus.api.service.JetonService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final CompteRepository comptes;
    private final AuthenticationManager authentification;
    private final JetonService jetons;

    public AuthController(CompteRepository comptes, AuthenticationManager authentification, JetonService jetons) {
        this.comptes = comptes;
        this.authentification = authentification;
        this.jetons = jetons;
    }

    @PostMapping("/token")
    public JetonReponse obtenirJeton(@Valid @RequestBody ConnexionRequete requete) {
        var resultat = authentification.authenticate(new UsernamePasswordAuthenticationToken(
            requete.identifiant().trim(), requete.motDePasse()));
        return jetons.creer(resultat);
    }

    @GetMapping("/me")
    public IdentiteCompteReponse identite(Authentication utilisateur) {
        Compte compte = comptes.findByIdentifiant(utilisateur.getName())
            .orElseThrow(() -> new java.util.NoSuchElementException("Account not found"));
        return new IdentiteCompteReponse(compte.getIdentifiant(), compte.getRole());
    }
}

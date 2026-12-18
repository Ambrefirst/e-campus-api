package com.ecampus.api.config;

import com.ecampus.api.entity.Compte;
import com.ecampus.api.repository.CompteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InitialisationAdministrateur implements ApplicationRunner {
    private final CompteRepository comptes;
    private final PasswordEncoder encodeur;
    private final String identifiant;
    private final String motDePasse;

    public InitialisationAdministrateur(
        CompteRepository comptes,
        PasswordEncoder encodeur,
        @Value("${app.admin.username:}") String identifiant,
        @Value("${app.admin.password:}") String motDePasse
    ) {
        this.comptes = comptes;
        this.encodeur = encodeur;
        this.identifiant = identifiant;
        this.motDePasse = motDePasse;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (identifiant.isBlank() && motDePasse.isBlank()) {
            if (!comptes.existsByRole(Compte.Role.ADMINISTRATEUR)) {
                throw new IllegalStateException(
                    "No administrator exists. Configure APP_ADMIN_USERNAME and APP_ADMIN_PASSWORD.");
            }
            return;
        }
        String nomCompte = identifiant.trim();
        if (nomCompte.isBlank() || motDePasse.length() < 12 || motDePasse.length() > 72) {
            throw new IllegalStateException(
                "Configure APP_ADMIN_USERNAME and an APP_ADMIN_PASSWORD between 12 and 72 characters.");
        }
        if (!comptes.existsByIdentifiant(nomCompte)) {
            comptes.save(new Compte(nomCompte, encodeur.encode(motDePasse),
                Compte.Role.ADMINISTRATEUR, null, null));
        }
    }
}

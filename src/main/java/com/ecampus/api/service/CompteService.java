package com.ecampus.api.service;

import com.ecampus.api.dto.ObjetsApi.CompteReponse;
import com.ecampus.api.dto.ObjetsApi.CompteRequete;
import com.ecampus.api.dto.ObjetsApi.CompteModificationRequete;
import com.ecampus.api.entity.Compte;
import com.ecampus.api.repository.CompteRepository;
import com.ecampus.api.repository.EnseignantRepository;
import com.ecampus.api.repository.EtudiantRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CompteService {
    private final CompteRepository comptes;
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final PasswordEncoder encodeur;

    public CompteService(
        CompteRepository comptes,
        EtudiantRepository etudiants,
        EnseignantRepository enseignants,
        PasswordEncoder encodeur
    ) {
        this.comptes = comptes;
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.encodeur = encodeur;
    }

    public List<CompteReponse> lister() {
        return comptes.findAll().stream().map(this::versReponse).toList();
    }

    public CompteReponse creer(CompteRequete requete) {
        String identifiant = requete.identifiant().trim();
        if (comptes.existsByIdentifiant(identifiant)) {
            throw new IllegalStateException("This username is already in use");
        }
        var etudiant = requete.etudiantId() == null ? null : etudiants.findById(requete.etudiantId())
            .orElseThrow(() -> new java.util.NoSuchElementException("Student not found"));
        var enseignant = requete.enseignantId() == null ? null : enseignants.findById(requete.enseignantId())
            .orElseThrow(() -> new java.util.NoSuchElementException("Teacher not found"));
        boolean roleCoherent = switch (requete.role()) {
            case ETUDIANT -> etudiant != null && enseignant == null;
            case ENSEIGNANT -> enseignant != null && etudiant == null;
            case ADMINISTRATEUR -> etudiant == null && enseignant == null;
        };
        if (!roleCoherent) {
            throw new IllegalArgumentException("Role must match a student, a teacher, or no profile for an administrator");
        }
        Compte compte = new Compte(identifiant, encodeur.encode(requete.motDePasse()),
            requete.role(), etudiant, enseignant);
        return versReponse(comptes.save(compte));
    }

    public void supprimer(int id) {
        Compte compte = comptes.findById(id)
            .orElseThrow(() -> new java.util.NoSuchElementException("Account not found"));
        if (compte.getRole() == Compte.Role.ADMINISTRATEUR && comptes.findAll().stream()
            .filter(c -> c.getRole() == Compte.Role.ADMINISTRATEUR).count() <= 1) {
            throw new IllegalStateException("The last administrator account cannot be deleted");
        }
        comptes.delete(compte);
    }

    public CompteReponse modifier(int id, CompteModificationRequete requete) {
        Compte compte = comptes.findById(id)
            .orElseThrow(() -> new java.util.NoSuchElementException("Account not found"));
        var etudiant = requete.etudiantId() == null ? null : etudiants.findById(requete.etudiantId())
            .orElseThrow(() -> new java.util.NoSuchElementException("Student not found"));
        var enseignant = requete.enseignantId() == null ? null : enseignants.findById(requete.enseignantId())
            .orElseThrow(() -> new java.util.NoSuchElementException("Teacher not found"));
        boolean roleCoherent = switch (requete.role()) {
            case ETUDIANT -> etudiant != null && enseignant == null;
            case ENSEIGNANT -> enseignant != null && etudiant == null;
            case ADMINISTRATEUR -> etudiant == null && enseignant == null;
        };
        if (!roleCoherent) {
            throw new IllegalArgumentException("Role must match a student, a teacher, or no profile for an administrator");
        }
        if (compte.getRole() == Compte.Role.ADMINISTRATEUR && requete.role() != Compte.Role.ADMINISTRATEUR
            && comptes.findByRole(Compte.Role.ADMINISTRATEUR).size() <= 1) {
            throw new IllegalStateException("The last administrator account cannot lose its role");
        }
        String hash = requete.motDePasse() == null || requete.motDePasse().isBlank()
            ? null : encodeur.encode(requete.motDePasse());
        compte.modifier(requete.role(), hash, etudiant, enseignant);
        return versReponse(comptes.save(compte));
    }

    private CompteReponse versReponse(Compte c) {
        return new CompteReponse(c.getId(), c.getIdentifiant(), c.getRole(),
            c.getEtudiant() == null ? null : c.getEtudiant().getId(),
            c.getEnseignant() == null ? null : c.getEnseignant().getId());
    }
}

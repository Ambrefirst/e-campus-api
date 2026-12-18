package com.ecampus.api.service;

import com.ecampus.api.dto.ObjetsApi.*;
import com.ecampus.api.entity.Compte;
import com.ecampus.api.repository.CompteRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EspaceEtudiantService {
    private final CompteRepository comptes;
    private final ServiceScolaire scolaire;
    private final GestionScolaireService gestion;
    private final CommunicationService communication;

    public EspaceEtudiantService(CompteRepository comptes, ServiceScolaire scolaire,
                                 GestionScolaireService gestion, CommunicationService communication) {
        this.comptes = comptes;
        this.scolaire = scolaire;
        this.gestion = gestion;
        this.communication = communication;
    }

    public Integer etudiantId(String identifiant) {
        return compteEtudiant(identifiant).getEtudiant().getId();
    }

    public ProfilEtudiantReponse profil(String identifiant) {
        Compte compte = compteEtudiant(identifiant);
        var etudiant = compte.getEtudiant();
        List<NoteReponse> notes = scolaire.notesEtudiant(etudiant.getId());
        BigDecimal sommePonderee = BigDecimal.ZERO;
        long poids = 0;
        Map<Integer, List<NoteReponse>> notesParMatiere = notes.stream()
            .collect(Collectors.groupingBy(note -> note.matiere().id()));
        for (List<NoteReponse> notesMatiere : notesParMatiere.values()) {
            int coefficient = notesMatiere.get(0).matiere().coefficient();
            BigDecimal sommeMatiere = notesMatiere.stream()
                .map(NoteReponse::note)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal moyenneMatiere = sommeMatiere.divide(
                BigDecimal.valueOf(notesMatiere.size()), 10, RoundingMode.HALF_UP);
            sommePonderee = sommePonderee.add(
                moyenneMatiere.multiply(BigDecimal.valueOf(coefficient)));
            poids += coefficient;
        }
        BigDecimal moyenne = poids == 0 ? null
            : sommePonderee.divide(BigDecimal.valueOf(poids), 2, RoundingMode.HALF_UP);
        ClasseReponse classe = etudiant.getClasse() == null ? null : new ClasseReponse(
            etudiant.getClasse().getId(), etudiant.getClasse().getCode(),
            etudiant.getClasse().getNom(), etudiant.getClasse().getAnneeScolaire());
        return new ProfilEtudiantReponse(
            new EtudiantReponse(etudiant.getId(), etudiant.getPrenom(), etudiant.getNom()),
            classe, notes, moyenne);
    }

    public List<SeanceReponse> emploiDuTemps(String identifiant) {
        var classe = compteEtudiant(identifiant).getEtudiant().getClasse();
        if (classe == null) return List.of();
        return gestion.emploiDuTempsClasse(classe.getId());
    }

    public List<DemandeDocumentReponse> demandes(String identifiant) {
        return scolaire.demandesEtudiant(etudiantId(identifiant));
    }

    @Transactional
    public DemandeDocumentReponse creerDemande(String identifiant, DemandeDocumentRequete requete) {
        return scolaire.creerDemandeDocument(etudiantId(identifiant), requete);
    }

    @Transactional
    public void annulerDemande(String identifiant, int demandeId) {
        scolaire.annulerDemandeDocument(etudiantId(identifiant), demandeId);
    }

    public List<NotificationReponse> notifications(String identifiant) {
        return communication.notifications(etudiantId(identifiant));
    }

    @Transactional
    public NotificationReponse marquerNotificationLue(String identifiant, int notificationId) {
        return communication.marquerNotificationLue(etudiantId(identifiant), notificationId);
    }

    private Compte compteEtudiant(String identifiant) {
        Compte compte = comptes.findByIdentifiant(identifiant)
            .orElseThrow(() -> new AccessDeniedException("A student account is required"));
        if (compte.getRole() != Compte.Role.ETUDIANT || compte.getEtudiant() == null) {
            throw new AccessDeniedException("A student account is required");
        }
        return compte;
    }
}

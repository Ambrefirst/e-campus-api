package com.ecampus.api.service;

import com.ecampus.api.dto.ObjetsApi.*;
import com.ecampus.api.entity.Absence;
import com.ecampus.api.entity.Compte;
import com.ecampus.api.entity.FraisScolarite;
import com.ecampus.api.repository.AbsenceRepository;
import com.ecampus.api.repository.CompteRepository;
import com.ecampus.api.repository.EtudiantRepository;
import com.ecampus.api.repository.FraisScolariteRepository;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SuiviVieEtudianteService {
    private final AbsenceRepository absences;
    private final FraisScolariteRepository frais;
    private final EtudiantRepository etudiants;
    private final CompteRepository comptes;

    public SuiviVieEtudianteService(AbsenceRepository absences, FraisScolariteRepository frais,
                                    EtudiantRepository etudiants, CompteRepository comptes) {
        this.absences = absences;
        this.frais = frais;
        this.etudiants = etudiants;
        this.comptes = comptes;
    }

    @Transactional(readOnly = true)
    public List<AbsenceReponse> listerAbsences() {
        return absences.findAllByOrderByDateDebutDesc().stream().map(this::versReponse).toList();
    }

    public AbsenceReponse declarerAbsence(AbsenceRequete requete) {
        if (!requete.dateDebut().isBefore(requete.dateFin())) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        var etudiant = etudiants.findById(requete.etudiantId())
            .orElseThrow(() -> new java.util.NoSuchElementException("Student not found"));
        return versReponse(absences.save(new Absence(requete.dateDebut(), requete.dateFin(),
            requete.motif().trim(), etudiant)));
    }

    public AbsenceReponse declarerAbsenceEtudiant(String identifiant, AbsenceEtudiantRequete requete) {
        if (!requete.dateDebut().isBefore(requete.dateFin())) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        int idEtudiant = etudiantId(identifiant);
        var etudiant = etudiants.findById(idEtudiant)
            .orElseThrow(() -> new java.util.NoSuchElementException("Student not found"));
        return versReponse(absences.save(new Absence(requete.dateDebut(), requete.dateFin(),
            requete.motif().trim(), etudiant)));
    }

    public AbsenceReponse examinerAbsence(int id, ExamenAbsenceRequete requete) {
        Absence absence = absences.findById(id)
            .orElseThrow(() -> new java.util.NoSuchElementException("Absence not found"));
        absence.examiner(requete.statut());
        return versReponse(absences.save(absence));
    }

    @Transactional(readOnly = true)
    public List<AbsenceReponse> absencesEtudiant(String identifiant) {
        int etudiantId = etudiantId(identifiant);
        return absences.findByEtudiantIdOrderByDateDebutDesc(etudiantId).stream()
            .map(this::versReponse).toList();
    }

    public AbsenceReponse justifierAbsence(String identifiant, int id, JustificationAbsenceRequete requete) {
        int etudiantId = etudiantId(identifiant);
        Absence absence = absences.findById(id)
            .orElseThrow(() -> new java.util.NoSuchElementException("Absence not found"));
        if (!absence.getEtudiant().getId().equals(etudiantId)) {
            throw new java.util.NoSuchElementException("Absence not found");
        }
        absence.soumettreJustification(requete.justification().trim());
        return versReponse(absences.save(absence));
    }

    @Transactional(readOnly = true)
    public List<FraisScolariteReponse> listerTousFrais() {
        return frais.findAllByOrderByDateEcheanceAsc().stream().map(this::versReponse).toList();
    }

    public FraisScolariteReponse creerFrais(FraisScolariteRequete requete) {
        var etudiant = etudiants.findById(requete.etudiantId())
            .orElseThrow(() -> new java.util.NoSuchElementException("Student not found"));
        FraisScolarite facture = new FraisScolarite(requete.libelle().trim(), requete.montant(),
            requete.devise().toUpperCase(java.util.Locale.ROOT), requete.dateEcheance(), etudiant);
        return versReponse(frais.save(facture));
    }

    public FraisScolariteReponse enregistrerPaiement(int id) {
        FraisScolarite facture = frais.findById(id)
            .orElseThrow(() -> new java.util.NoSuchElementException("Tuition fee not found"));
        facture.enregistrerPaiement();
        return versReponse(frais.save(facture));
    }

    public FraisScolariteReponse annulerFrais(int id) {
        FraisScolarite facture = frais.findById(id)
            .orElseThrow(() -> new java.util.NoSuchElementException("Tuition fee not found"));
        facture.annuler();
        return versReponse(frais.save(facture));
    }

    @Transactional(readOnly = true)
    public List<FraisScolariteReponse> fraisEtudiant(String identifiant) {
        return frais.findByEtudiantIdOrderByDateEcheanceAsc(etudiantId(identifiant)).stream()
            .map(this::versReponse).toList();
    }

    private int etudiantId(String identifiant) {
        Compte compte = comptes.findByIdentifiant(identifiant)
            .orElseThrow(() -> new AccessDeniedException("A student account is required"));
        if (compte.getRole() != Compte.Role.ETUDIANT || compte.getEtudiant() == null) {
            throw new AccessDeniedException("A student account is required");
        }
        return compte.getEtudiant().getId();
    }

    private AbsenceReponse versReponse(Absence a) {
        return new AbsenceReponse(a.getId(), a.getDateDebut(), a.getDateFin(), a.getMotif(),
            a.getJustification(), a.getStatut(), a.getEtudiant().getId());
    }

    private FraisScolariteReponse versReponse(FraisScolarite f) {
        return new FraisScolariteReponse(f.getId(), f.getLibelle(), f.getMontant(), f.getDevise(),
            f.getDateEcheance(), f.getStatut(), f.getDatePaiement(), f.getEtudiant().getId());
    }
}

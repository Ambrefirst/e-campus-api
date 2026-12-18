package com.ecampus.api.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CycleVieEtudianteTest {
    @Test
    void uneDemandeClotureeNePeutPasEtreTraitee() {
        Etudiant etudiant = new Etudiant("Amina", "Mba");
        DemandeDocument demande = new DemandeDocument(
            DemandeDocument.TypeDemande.ATTESTATION, "Attestation de scolarité", etudiant);

        assertEquals(DemandeDocument.StatutDemande.EN_ATTENTE, demande.getStatut());
        demande.annuler();

        assertEquals(DemandeDocument.StatutDemande.ANNULEE, demande.getStatut());
        assertThrows(IllegalStateException.class, () ->
            demande.traiter(DemandeDocument.StatutDemande.TRAITEE, "Document prêt"));
    }

    @Test
    void uneAbsencePeutEtreJustifieePuisReexamineeApresRefus() {
        Absence absence = new Absence(LocalDateTime.now(), LocalDateTime.now().plusHours(2),
            "Absence en cours", new Etudiant("Amina", "Mba"));

        absence.soumettreJustification("Certificat médical fourni au secrétariat");
        assertEquals(Absence.Statut.JUSTIFICATIF_EN_ATTENTE, absence.getStatut());
        absence.examiner(Absence.Statut.REFUSEE);
        absence.soumettreJustification("Justificatif corrigé");
        absence.examiner(Absence.Statut.JUSTIFIEE);

        assertEquals(Absence.Statut.JUSTIFIEE, absence.getStatut());
    }

    @Test
    void unFraisPayeNePeutPasEtreAnnuleOuPayeDeuxFois() {
        FraisScolarite frais = new FraisScolarite("Inscription", new BigDecimal("250.00"), "XAF",
            LocalDate.now().plusDays(30), new Etudiant("Amina", "Mba"));

        frais.enregistrerPaiement();

        assertEquals(FraisScolarite.Statut.PAYE, frais.getStatut());
        assertThrows(IllegalStateException.class, frais::enregistrerPaiement);
        assertThrows(IllegalStateException.class, frais::annuler);
    }
}

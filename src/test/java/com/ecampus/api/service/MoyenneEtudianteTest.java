package com.ecampus.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ecampus.api.dto.ObjetsApi.EnseignantReponse;
import com.ecampus.api.dto.ObjetsApi.EtudiantReponse;
import com.ecampus.api.dto.ObjetsApi.MatiereReponse;
import com.ecampus.api.dto.ObjetsApi.NoteReponse;
import com.ecampus.api.entity.Compte;
import com.ecampus.api.entity.Etudiant;
import com.ecampus.api.entity.Note;
import com.ecampus.api.repository.CompteRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MoyenneEtudianteTest {
    @Test
    void moyenneChaqueMatiereAvantDAppliquerSonCoefficient() {
        var comptes = mock(CompteRepository.class);
        var scolaire = mock(ServiceScolaire.class);
        Etudiant etudiant = mock(Etudiant.class);
        when(etudiant.getId()).thenReturn(7);
        when(etudiant.getPrenom()).thenReturn("Amina");
        when(etudiant.getNom()).thenReturn("Mba");
        when(comptes.findByIdentifiant("amina")).thenReturn(Optional.of(
            new Compte("amina", "hash", Compte.Role.ETUDIANT, etudiant, null)));
        when(scolaire.notesEtudiant(7)).thenReturn(List.of(
            note(10, 1, 2), note(20, 1, 2), note(0, 2, 1)));
        var service = new EspaceEtudiantService(
            comptes, scolaire, mock(GestionScolaireService.class), mock(CommunicationService.class));

        var profil = service.profil("amina");

        assertEquals(new BigDecimal("10.00"), profil.moyenne());
    }

    private NoteReponse note(int valeur, int matiereId, int coefficient) {
        return new NoteReponse(1, BigDecimal.valueOf(valeur), Note.TypeEvaluation.EXAMEN,
            "2026-2027-S1", LocalDateTime.of(2026, 12, 1, 8, 0),
            new EtudiantReponse(7, "Amina", "Mba"),
            new MatiereReponse(matiereId, "MAT" + matiereId, "Matière", coefficient),
            new EnseignantReponse(3, "Paul", "Nziengui", "paul@example.com", List.of()));
    }
}

package com.ecampus.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ecampus.api.dto.ObjetsApi.AbsenceEtudiantRequete;
import com.ecampus.api.entity.Compte;
import com.ecampus.api.entity.Etudiant;
import com.ecampus.api.entity.Absence;
import com.ecampus.api.repository.AbsenceRepository;
import com.ecampus.api.repository.CompteRepository;
import com.ecampus.api.repository.EtudiantRepository;
import com.ecampus.api.repository.FraisScolariteRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DeclarationAbsenceEtudiantTest {
    @Test
    void rattacheLaDeclarationALEtudiantDuCompteConnecte() {
        var absences = mock(AbsenceRepository.class);
        var etudiants = mock(EtudiantRepository.class);
        var comptes = mock(CompteRepository.class);
        Etudiant etudiant = mock(Etudiant.class);
        when(etudiant.getId()).thenReturn(27);
        when(comptes.findByIdentifiant("amina")).thenReturn(Optional.of(
            new Compte("amina", "hash", Compte.Role.ETUDIANT, etudiant, null)));
        when(etudiants.findById(27)).thenReturn(Optional.of(etudiant));
        when(absences.save(any(Absence.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var service = new SuiviVieEtudianteService(
            absences, mock(FraisScolariteRepository.class), etudiants, comptes);

        var reponse = service.declarerAbsenceEtudiant("amina", new AbsenceEtudiantRequete(
            LocalDateTime.of(2026, 12, 9, 9, 0),
            LocalDateTime.of(2026, 12, 9, 10, 0), "Rendez-vous médical"));

        assertEquals(27, reponse.etudiantId());
        verify(etudiants).findById(27);
    }

    @Test
    void refuseUnePeriodeInvalideAvantTouteEcriture() {
        var absences = mock(AbsenceRepository.class);
        var service = new SuiviVieEtudianteService(
            absences, mock(FraisScolariteRepository.class),
            mock(EtudiantRepository.class), mock(CompteRepository.class));

        assertThrows(IllegalArgumentException.class, () -> service.declarerAbsenceEtudiant(
            "amina", new AbsenceEtudiantRequete(
                LocalDateTime.of(2026, 12, 9, 10, 0),
                LocalDateTime.of(2026, 12, 9, 9, 0), "Période invalide")));
        verify(absences, org.mockito.Mockito.never()).save(any(Absence.class));
    }
}

package com.ecampus.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ecampus.api.dto.ObjetsApi.EtudiantRequete;
import com.ecampus.api.dto.ObjetsApi.NoteRequete;
import com.ecampus.api.entity.Enseignant;
import com.ecampus.api.entity.Etudiant;
import com.ecampus.api.entity.Matiere;
import com.ecampus.api.entity.Note;
import com.ecampus.api.repository.EnseignantRepository;
import com.ecampus.api.repository.EtudiantRepository;
import com.ecampus.api.repository.MatiereRepository;
import com.ecampus.api.repository.NoteRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServiceScolaireTest {
    @Mock private EtudiantRepository etudiants;
    @Mock private MatiereRepository matieres;
    @Mock private EnseignantRepository enseignants;
    @Mock private NoteRepository notes;

    private ServiceScolaire service;

    @BeforeEach
    void setUp() {
        service = new ServiceScolaire(etudiants, matieres, enseignants, notes);
    }

    @Test
    void creerEtudiantNettoieLesEspacesEtRetourneLaReponse() {
        when(etudiants.save(any(Etudiant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var reponse = service.creerEtudiant(new EtudiantRequete(" Amina ", " Mba "));

        assertEquals("Amina", reponse.prenom());
        assertEquals("Mba", reponse.nom());
    }

    @Test
    void modifierPartiellementEtudiantNeChangeQueLesChampsFournis() throws Exception {
        Etudiant etudiant = new Etudiant("Amina", "Mba");
        when(etudiants.findById(1)).thenReturn(Optional.of(etudiant));
        when(etudiants.save(etudiant)).thenReturn(etudiant);

        var reponse = service.modifierPartiellementEtudiant(
            1, new ObjectMapper().readTree("{\"nom\":\"Mba-Nguema\"}"));

        assertEquals("Amina", etudiant.getPrenom());
        assertEquals("Mba-Nguema", etudiant.getNom());
        assertEquals("Mba-Nguema", reponse.nom());
    }

    @Test
    void obtenirEtudiantAbsentSignaleUneRessourceIntrouvable() {
        when(etudiants.findById(42)).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class, () -> service.obtenirEtudiant(42));
    }

    @Test
    void creerNoteAssocieLesEntitesEtRetourneLeursDonnees() {
        Etudiant etudiant = new Etudiant("Amina", "Mba");
        Matiere matiere = new Matiere("INFO101", "Informatique", 3);
        Enseignant enseignant = new Enseignant("Paul", "Nziengui", "paul@example.com");
        when(etudiants.findById(1)).thenReturn(Optional.of(etudiant));
        when(matieres.findById(2)).thenReturn(Optional.of(matiere));
        when(enseignants.findById(3)).thenReturn(Optional.of(enseignant));
        when(notes.save(any(Note.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var reponse = service.creerNote(new NoteRequete(new BigDecimal("15.50"), 1, 2, 3));

        assertEquals(new BigDecimal("15.50"), reponse.note());
        assertEquals("Amina", reponse.etudiant().prenom());
        assertEquals("INFO101", reponse.matiere().code());
        assertEquals("paul@example.com", reponse.enseignant().adresseMail());
    }

    @Test
    void modifierNoteRefuseUneValeurHorsLimites() throws Exception {
        Note note = new Note(new BigDecimal("15"), new Etudiant("Amina", "Mba"),
            new Matiere("INFO101", "Informatique", 3),
            new Enseignant("Paul", "Nziengui", "paul@example.com"));
        when(notes.findById(1)).thenReturn(Optional.of(note));

        assertThrows(IllegalArgumentException.class, () -> service.modifierPartiellementNote(
            1, new ObjectMapper().readTree("{\"note\":21}")));
    }
}

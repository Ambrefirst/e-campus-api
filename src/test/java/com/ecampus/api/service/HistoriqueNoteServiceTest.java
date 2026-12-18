package com.ecampus.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ecampus.api.entity.Compte;
import com.ecampus.api.entity.Enseignant;
import com.ecampus.api.entity.Etudiant;
import com.ecampus.api.entity.HistoriqueNote;
import com.ecampus.api.entity.Matiere;
import com.ecampus.api.entity.Note;
import com.ecampus.api.repository.ClasseRepository;
import com.ecampus.api.repository.CompteRepository;
import com.ecampus.api.repository.DemandeDocumentRepository;
import com.ecampus.api.repository.EnseignantRepository;
import com.ecampus.api.repository.EtudiantRepository;
import com.ecampus.api.repository.HistoriqueNoteRepository;
import com.ecampus.api.repository.MatiereRepository;
import com.ecampus.api.repository.NoteRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.json.JsonMapper;

class HistoriqueNoteServiceTest {
    @Test
    void patchAnglaisDesNotesEstAppliqueEtLesValeursInternesRestentCompatibles() throws Exception {
        var enseignants = mock(EnseignantRepository.class);
        var etudiants = mock(EtudiantRepository.class);
        var matieres = mock(MatiereRepository.class);
        var notes = mock(NoteRepository.class);
        var historiques = mock(HistoriqueNoteRepository.class);
        var note = mock(Note.class);
        var etudiant = mock(Etudiant.class);
        var matiere = mock(Matiere.class);
        var enseignant = mock(Enseignant.class);
        LocalDateTime recordedAt = LocalDateTime.of(2026, 9, 1, 8, 0);

        when(notes.findById(11)).thenReturn(Optional.of(note));
        when(notes.save(note)).thenReturn(note);
        when(note.getId()).thenReturn(11);
        when(note.getNote()).thenReturn(new BigDecimal("12.00"));
        when(note.getTypeEvaluation()).thenReturn(Note.TypeEvaluation.AUTRE);
        when(note.getPeriode()).thenReturn("INDETERMINEE");
        when(note.getDateEnregistrement()).thenReturn(recordedAt);
        when(note.getEtudiant()).thenReturn(etudiant);
        when(note.getMatiere()).thenReturn(matiere);
        when(note.getEnseignant()).thenReturn(enseignant);
        when(etudiant.getId()).thenReturn(5);
        when(etudiant.getPrenom()).thenReturn("Amina");
        when(etudiant.getNom()).thenReturn("Mba");
        when(matiere.getId()).thenReturn(7);
        when(matiere.getCode()).thenReturn("INFO101");
        when(matiere.getNom()).thenReturn("Informatique");
        when(matiere.getCoefficient()).thenReturn(2);
        when(enseignant.getId()).thenReturn(3);
        when(enseignant.getPrenom()).thenReturn("Paul");
        when(enseignant.getNom()).thenReturn("Nziengui");
        when(enseignant.getAdresseMail()).thenReturn("paul@example.com");
        when(enseignant.getMatieres()).thenReturn(Set.of(matiere));

        var service = new ServiceScolaire(etudiants, matieres, enseignants, notes,
            mock(DemandeDocumentRepository.class), mock(ClasseRepository.class),
            mock(CompteRepository.class), historiques, mock(GestionScolaireService.class));
        var patch = JsonMapper.builder().build().readTree(
            "{\"score\":15.5,\"evaluationType\":\"EXAM\",\"term\":\"UNSPECIFIED\"}");

        service.modifierPartiellementNote(11, patch, "admin");

        verify(note).setNote(new BigDecimal("15.5"));
        verify(note).setTypeEvaluation(Note.TypeEvaluation.EXAMEN);
        verify(note).setPeriode("INDETERMINEE");
    }

    @Test
    void enregistreLaValeurAvantEtApresCorrectionAvecLeCompteEnseignant() {
        var enseignants = mock(EnseignantRepository.class);
        var etudiants = mock(EtudiantRepository.class);
        var matieres = mock(MatiereRepository.class);
        var notes = mock(NoteRepository.class);
        var comptes = mock(CompteRepository.class);
        var historiques = mock(HistoriqueNoteRepository.class);
        Enseignant enseignant = mock(Enseignant.class);
        Etudiant etudiant = mock(Etudiant.class);
        Matiere matiere = mock(Matiere.class);
        Note note = mock(Note.class);
        when(enseignant.getId()).thenReturn(3);
        when(enseignant.getMatieres()).thenReturn(Set.of(matiere));
        when(enseignant.getPrenom()).thenReturn("Paul");
        when(enseignant.getNom()).thenReturn("Nziengui");
        when(enseignant.getAdresseMail()).thenReturn("paul@example.com");
        when(etudiant.getId()).thenReturn(5);
        when(etudiant.getPrenom()).thenReturn("Amina");
        when(etudiant.getNom()).thenReturn("Mba");
        when(matiere.getId()).thenReturn(7);
        when(matiere.getCode()).thenReturn("INFO101");
        when(matiere.getNom()).thenReturn("Informatique");
        when(matiere.getCoefficient()).thenReturn(2);
        when(note.getId()).thenReturn(11);
        when(note.getNote()).thenReturn(new BigDecimal("12.00"));
        when(note.getDateEnregistrement()).thenReturn(LocalDateTime.of(2026, 9, 1, 8, 0));
        when(note.getEtudiant()).thenReturn(etudiant);
        when(note.getMatiere()).thenReturn(matiere);
        when(note.getEnseignant()).thenReturn(enseignant);
        when(comptes.findByIdentifiant("prof")).thenReturn(Optional.of(
            new Compte("prof", "hash", Compte.Role.ENSEIGNANT, null, enseignant)));
        when(notes.findById(11)).thenReturn(Optional.of(note));
        when(notes.save(note)).thenReturn(note);
        var service = new ServiceScolaire(etudiants, matieres, enseignants, notes,
            mock(DemandeDocumentRepository.class), mock(ClasseRepository.class), comptes,
            historiques, mock(GestionScolaireService.class));

        service.modifierNoteEnseignant("prof", 11, new BigDecimal("15.50"));

        ArgumentCaptor<HistoriqueNote> capture = ArgumentCaptor.forClass(HistoriqueNote.class);
        verify(historiques).save(capture.capture());
        assertEquals(new BigDecimal("12.00"), capture.getValue().getAncienneNote());
        assertEquals(new BigDecimal("15.50"), capture.getValue().getNouvelleNote());
        assertEquals("prof", capture.getValue().getModifiePar());
    }
}

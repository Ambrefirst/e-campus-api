package com.ecampus.api.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ecampus.api.entity.Classe;
import com.ecampus.api.entity.Enseignant;
import com.ecampus.api.entity.Matiere;
import com.ecampus.api.entity.Seance;
import com.ecampus.api.repository.ClasseRepository;
import com.ecampus.api.repository.EnseignantRepository;
import com.ecampus.api.repository.EtudiantRepository;
import com.ecampus.api.repository.MatiereRepository;
import com.ecampus.api.repository.SeanceRepository;
import com.ecampus.api.service.GestionScolaireService;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class GestionScolaireServiceTest {
    @Test
    void refuseUnChevauchementPourLaMemeClasse() {
        Classe classe = mock(Classe.class);
        when(classe.getId()).thenReturn(1);
        Enseignant enseignant = mock(Enseignant.class);
        when(enseignant.getId()).thenReturn(2);
        Matiere matiere = mock(Matiere.class);
        when(matiere.getId()).thenReturn(3);
        Seance existante = mock(Seance.class);
        when(existante.getId()).thenReturn(4);
        when(existante.getClasse()).thenReturn(classe);
        when(existante.getEnseignant()).thenReturn(enseignant);
        when(existante.getSalle()).thenReturn("A101");
        when(existante.getHeureDebut()).thenReturn(LocalTime.of(9, 0));
        when(existante.getHeureFin()).thenReturn(LocalTime.of(10, 0));

        SeanceRepository seances = mock(SeanceRepository.class);
        when(seances.findByJour(DayOfWeek.MONDAY)).thenReturn(List.of(existante));
        GestionScolaireService service = new GestionScolaireService(
            mock(ClasseRepository.class), mock(EtudiantRepository.class),
            mock(MatiereRepository.class), mock(EnseignantRepository.class), seances);

        var requete = new com.ecampus.api.dto.ObjetsApi.SeanceRequete(
            DayOfWeek.MONDAY, LocalTime.of(9, 30), LocalTime.of(10, 30),
            "B202", 1, 3, 5);

        assertThrows(IllegalStateException.class, () -> service.creerSeance(requete));
    }
}

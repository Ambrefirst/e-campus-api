package com.ecampus.api.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ecampus.api.dto.ObjetsApi.ClasseReponse;
import com.ecampus.api.dto.ObjetsApi.CompteReponse;
import com.ecampus.api.dto.ObjetsApi.EtudiantReponse;
import com.ecampus.api.dto.ObjetsApi.EtudiantRequete;
import com.ecampus.api.dto.ObjetsApi.NotificationReponse;
import com.ecampus.api.entity.Absence;
import com.ecampus.api.entity.Compte;
import com.ecampus.api.entity.DemandeDocument;
import com.ecampus.api.entity.FraisScolarite;
import com.ecampus.api.entity.Note;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class ContratJsonAnglaisTest {
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void lesReponsesUtilisentLesNomsAnglaisEtLesAnciennesRequetesRestentAcceptees() throws Exception {
        String studentResponse = json.writeValueAsString(new EtudiantReponse(1, "Amina", "Diallo"));
        String classResponse = json.writeValueAsString(new ClasseReponse(2, "L3", "Licence 3", "2025-2026"));
        String notificationResponse = json.writeValueAsString(
            new NotificationReponse(3, "Welcome", "Welcome to e-Campus", LocalDateTime.now(), false));
        String accountResponse = json.writeValueAsString(new CompteReponse(4, "amina", Compte.Role.ETUDIANT, 1, null));
        var oldRequest = json.readValue(
            "{\"prenom\":\"Amina\",\"nom\":\"Diallo\",\"classeId\":2}", EtudiantRequete.class);

        assertTrue(studentResponse.contains("\"firstName\":\"Amina\""));
        assertTrue(studentResponse.contains("\"lastName\":\"Diallo\""));
        assertTrue(classResponse.contains("\"name\":\"Licence 3\""));
        assertTrue(classResponse.contains("\"academicYear\":\"2025-2026\""));
        assertTrue(notificationResponse.contains("\"title\":\"Welcome\""));
        assertTrue(notificationResponse.contains("\"content\":\"Welcome to e-Campus\""));
        assertTrue(accountResponse.contains("\"role\":\"STUDENT\""));
        assertEquals("Amina", oldRequest.prenom());
        assertEquals(2, oldRequest.classeId());
    }

    @Test
    void lesRolesAcceptentLeurAncienNomEtLeNomAnglais() throws Exception {
        assertEquals(Compte.Role.ETUDIANT, json.readValue("\"STUDENT\"", Compte.Role.class));
        assertEquals(Compte.Role.ETUDIANT, json.readValue("\"ETUDIANT\"", Compte.Role.class));
    }

    @Test
    void lesEnumsMetierSontAnglaisDansLeJsonEtGardentLesAnciensAliasEnEntree() throws Exception {
        assertEquals("\"EXAM\"", json.writeValueAsString(Note.TypeEvaluation.EXAMEN));
        assertEquals(Note.TypeEvaluation.EXAMEN, json.readValue("\"EXAMEN\"", Note.TypeEvaluation.class));
        assertEquals("\"PENDING\"", json.writeValueAsString(DemandeDocument.StatutDemande.EN_ATTENTE));
        assertEquals(DemandeDocument.TypeDemande.CERTIFICAT,
            json.readValue("\"CERTIFICAT\"", DemandeDocument.TypeDemande.class));
        assertEquals("\"JUSTIFIED\"", json.writeValueAsString(Absence.Statut.JUSTIFIEE));
        assertEquals("\"PAID\"", json.writeValueAsString(FraisScolarite.Statut.PAYE));
    }
}

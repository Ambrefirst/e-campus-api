package com.ecampus.api.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ecampus.api.dto.ObjetsApi.ClasseReponse;
import com.ecampus.api.dto.ObjetsApi.EnseignantReponse;
import com.ecampus.api.dto.ObjetsApi.MatiereReponse;
import com.ecampus.api.dto.ObjetsApi.SeanceReponse;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalendrierIcsServiceTest {
    private final CalendrierIcsService service = new CalendrierIcsService();

    @Test
    void exporteUneSeanceHebdomadaireAvecLesValeursEchappees() {
        var seance = new SeanceReponse(17, DayOfWeek.MONDAY,
            LocalTime.of(9, 0), LocalTime.of(10, 30), "A,101",
            new ClasseReponse(1, "L1", "Licence 1", "2026-2027"),
            new MatiereReponse(2, "PHY", "Physique, chimie", 2),
            new EnseignantReponse(3, "Élodie", "Martin", "elodie@example.com", List.of()));

        String calendrier = service.generer(List.of(seance), LocalDate.of(2026, 12, 9));

        assertTrue(calendrier.contains("DTSTART:20261214T090000"));
        assertTrue(calendrier.contains("DTEND:20261214T103000"));
        assertTrue(calendrier.contains("RRULE:FREQ=WEEKLY;BYDAY=MO"));
        assertTrue(calendrier.contains("SUMMARY:Physique\\, chimie"));
        assertTrue(calendrier.contains("LOCATION:A\\,101"));
        for (String ligne : calendrier.split("\r\n")) {
            assertTrue(ligne.getBytes(StandardCharsets.UTF_8).length <= 75);
        }
    }
}

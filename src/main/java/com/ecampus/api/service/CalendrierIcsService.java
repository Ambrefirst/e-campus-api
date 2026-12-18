package com.ecampus.api.service;

import com.ecampus.api.dto.ObjetsApi.SeanceReponse;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CalendrierIcsService {
    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
    private static final DateTimeFormatter HORODATAGE = DateTimeFormatter
        .ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    public String generer(List<SeanceReponse> seances, LocalDate dateReference) {
        StringBuilder calendrier = new StringBuilder();
        ligne(calendrier, "BEGIN:VCALENDAR");
        ligne(calendrier, "VERSION:2.0");
        ligne(calendrier, "PRODID:-//e-Campus//Emploi du temps//FR");
        ligne(calendrier, "CALSCALE:GREGORIAN");
        for (SeanceReponse seance : seances) {
            LocalDate debut = dateReference.with(TemporalAdjusters.nextOrSame(seance.jour()));
            String enseignant = seance.enseignant().prenom() + " " + seance.enseignant().nom();
            ligne(calendrier, "BEGIN:VEVENT");
            ligne(calendrier, "UID:seance-" + seance.id() + "@e-campus");
            ligne(calendrier, "DTSTAMP:" + HORODATAGE.format(java.time.Instant.now()));
            ligne(calendrier, "DTSTART:" + DATE_HEURE.format(debut.atTime(seance.heureDebut())));
            ligne(calendrier, "DTEND:" + DATE_HEURE.format(debut.atTime(seance.heureFin())));
            ligne(calendrier, "RRULE:FREQ=WEEKLY;BYDAY=" + jourIcs(seance.jour()));
            ligne(calendrier, "SUMMARY:" + echapper(seance.matiere().nom()));
            ligne(calendrier, "LOCATION:" + echapper(seance.salle()));
            ligne(calendrier, "DESCRIPTION:" + echapper(
                "Classe : " + seance.classe().nom() + "\nEnseignant : " + enseignant));
            ligne(calendrier, "END:VEVENT");
        }
        ligne(calendrier, "END:VCALENDAR");
        return calendrier.toString();
    }

    private String jourIcs(DayOfWeek jour) {
        return switch (jour) {
            case MONDAY -> "MO";
            case TUESDAY -> "TU";
            case WEDNESDAY -> "WE";
            case THURSDAY -> "TH";
            case FRIDAY -> "FR";
            case SATURDAY -> "SA";
            case SUNDAY -> "SU";
        };
    }

    private String echapper(String valeur) {
        return valeur.replace("\\", "\\\\")
            .replace(";", "\\;")
            .replace(",", "\\,")
            .replace("\r\n", "\\n")
            .replace("\n", "\\n")
            .replace("\r", "\\n");
    }

    private void ligne(StringBuilder calendrier, String contenu) {
        int octetsLigne = 0;
        for (int position = 0; position < contenu.length();) {
            int point = contenu.codePointAt(position);
            String caractere = new String(Character.toChars(point));
            int taille = caractere.getBytes(StandardCharsets.UTF_8).length;
            if (octetsLigne + taille > 75) {
                calendrier.append("\r\n ");
                octetsLigne = 1;
            }
            calendrier.append(caractere);
            octetsLigne += taille;
            position += Character.charCount(point);
        }
        calendrier.append("\r\n");
    }
}

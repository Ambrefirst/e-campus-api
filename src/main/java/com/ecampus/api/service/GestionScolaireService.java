package com.ecampus.api.service;

import com.ecampus.api.dto.ObjetsApi.*;
import com.ecampus.api.entity.*;
import com.ecampus.api.repository.*;
import java.time.DayOfWeek;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GestionScolaireService {
    private final ClasseRepository classes;
    private final EtudiantRepository etudiants;
    private final MatiereRepository matieres;
    private final EnseignantRepository enseignants;
    private final SeanceRepository seances;

    public GestionScolaireService(ClasseRepository classes, EtudiantRepository etudiants,
                                  MatiereRepository matieres, EnseignantRepository enseignants,
                                  SeanceRepository seances) {
        this.classes = classes;
        this.etudiants = etudiants;
        this.matieres = matieres;
        this.enseignants = enseignants;
        this.seances = seances;
    }

    public List<ClasseReponse> listerClasses() {
        return classes.findAll().stream().map(this::versReponse).toList();
    }

    public ClasseReponse creerClasse(ClasseRequete requete) {
        return versReponse(classes.save(new Classe(
            requete.code().trim(), requete.nom().trim(), requete.anneeScolaire().trim())));
    }

    public ClasseReponse remplacerClasse(int id, ClasseRequete requete) {
        Classe classe = trouverClasse(id);
        classe.setCode(requete.code().trim());
        classe.setNom(requete.nom().trim());
        classe.setAnneeScolaire(requete.anneeScolaire().trim());
        return versReponse(classes.save(classe));
    }

    public void supprimerClasse(int id) {
        Classe classe = trouverClasse(id);
        if (etudiants.existsByClasseId(id)) {
            throw new IllegalStateException("Remove the students from this class first");
        }
        classes.delete(classe);
    }

    public EtudiantReponse affecterEtudiant(int etudiantId, int classeId) {
        Etudiant etudiant = etudiants.findById(etudiantId)
            .orElseThrow(() -> introuvable("student", etudiantId));
        etudiant.setClasse(trouverClasse(classeId));
        etudiants.save(etudiant);
        return new EtudiantReponse(etudiant.getId(), etudiant.getPrenom(), etudiant.getNom());
    }

    public List<SeanceReponse> emploiDuTempsClasse(int classeId) {
        trouverClasse(classeId);
        return seances.findByClasseIdOrderByJourAscHeureDebutAsc(classeId)
            .stream().map(this::versReponse).toList();
    }

    public List<SeanceReponse> emploiDuTempsEnseignant(int enseignantId) {
        return seances.findByEnseignantIdOrderByJourAscHeureDebutAsc(enseignantId)
            .stream().map(this::versReponse).toList();
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public SeanceReponse creerSeance(SeanceRequete requete) {
        validerHoraire(requete.jour(), requete.heureDebut(), requete.heureFin(), requete.salle(),
            requete.classeId(), requete.enseignantId(), null);
        Seance seance = new Seance(requete.jour(), requete.heureDebut(), requete.heureFin(),
            requete.salle().trim(), trouverClasse(requete.classeId()),
            trouverMatiere(requete.matiereId()), trouverEnseignant(requete.enseignantId()));
        return versReponse(seances.save(seance));
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public SeanceReponse modifierSeance(int id, SeanceRequete requete) {
        Seance seance = seances.findById(id).orElseThrow(() -> introuvable("timetable entry", id));
        validerHoraire(requete.jour(), requete.heureDebut(), requete.heureFin(), requete.salle(),
            requete.classeId(), requete.enseignantId(), id);
        seance.modifier(requete.jour(), requete.heureDebut(), requete.heureFin(), requete.salle().trim(),
            trouverClasse(requete.classeId()), trouverMatiere(requete.matiereId()),
            trouverEnseignant(requete.enseignantId()));
        return versReponse(seances.save(seance));
    }

    public void supprimerSeance(int id) {
        Seance seance = seances.findById(id).orElseThrow(() -> introuvable("timetable entry", id));
        seances.delete(seance);
    }

    private void validerHoraire(DayOfWeek jour, java.time.LocalTime debut, java.time.LocalTime fin,
                                String salle, int classeId, int enseignantId, Integer seanceIgnoree) {
        if (!debut.isBefore(fin)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
        for (Seance existante : seances.findByJour(jour)) {
            if (existante.getId().equals(seanceIgnoree)) continue;
            boolean chevauchement = debut.isBefore(existante.getHeureFin())
                && existante.getHeureDebut().isBefore(fin);
            if (chevauchement && (existante.getClasse().getId() == classeId
                || existante.getEnseignant().getId() == enseignantId
                || existante.getSalle().equalsIgnoreCase(salle.trim()))) {
                throw new IllegalStateException("Timetable conflict for the class, teacher, or room");
            }
        }
    }

    private Classe trouverClasse(Integer id) {
        return classes.findById(id).orElseThrow(() -> introuvable("class", id));
    }
    private Matiere trouverMatiere(Integer id) {
        return matieres.findById(id).orElseThrow(() -> introuvable("subject", id));
    }
    private Enseignant trouverEnseignant(Integer id) {
        return enseignants.findById(id).orElseThrow(() -> introuvable("teacher", id));
    }
    private ClasseReponse versReponse(Classe c) {
        return new ClasseReponse(c.getId(), c.getCode(), c.getNom(), c.getAnneeScolaire());
    }
    private SeanceReponse versReponse(Seance s) {
        return new SeanceReponse(s.getId(), s.getJour(), s.getHeureDebut(), s.getHeureFin(), s.getSalle(),
            versReponse(s.getClasse()), new MatiereReponse(s.getMatiere().getId(), s.getMatiere().getCode(),
                s.getMatiere().getNom(), s.getMatiere().getCoefficient()),
            new EnseignantReponse(s.getEnseignant().getId(), s.getEnseignant().getPrenom(),
                s.getEnseignant().getNom(), s.getEnseignant().getAdresseMail(), List.of()));
    }
    private RuntimeException introuvable(String type, Integer id) {
        return new java.util.NoSuchElementException(type + " not found: " + id);
    }
}

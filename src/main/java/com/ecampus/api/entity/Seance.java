package com.ecampus.api.entity;

import lombok.Getter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity
@Table(name = "seance")
@Getter
public class Seance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 12)
    @Enumerated(EnumType.STRING)
    private DayOfWeek jour;

    @Column(name = "heure_debut", nullable = false)
    private LocalTime heureDebut;

    @Column(name = "heure_fin", nullable = false)
    private LocalTime heureFin;

    @Column(nullable = false, length = 50)
    private String salle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classe_id", nullable = false)
    private Classe classe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "matiere_id", nullable = false)
    private Matiere matiere;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseignant_id", nullable = false)
    private Enseignant enseignant;

    protected Seance() {}

    public Seance(DayOfWeek jour, LocalTime heureDebut, LocalTime heureFin, String salle,
                  Classe classe, Matiere matiere, Enseignant enseignant) {
        this.jour = jour;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
        this.salle = salle;
        this.classe = classe;
        this.matiere = matiere;
        this.enseignant = enseignant;
    }
    public void modifier(DayOfWeek jour, LocalTime debut, LocalTime fin, String salle,
                         Classe classe, Matiere matiere, Enseignant enseignant) {
        this.jour = jour;
        this.heureDebut = debut;
        this.heureFin = fin;
        this.salle = salle;
        this.classe = classe;
        this.matiere = matiere;
        this.enseignant = enseignant;
    }
}

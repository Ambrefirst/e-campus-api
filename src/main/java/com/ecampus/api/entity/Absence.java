package com.ecampus.api.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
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
import java.time.LocalDateTime;

@Entity
@Table(name = "absence")
@Getter
public class Absence {
    public enum Statut {
        @JsonProperty("TO_JUSTIFY") @JsonAlias("A_JUSTIFIER") A_JUSTIFIER,
        @JsonProperty("JUSTIFICATION_PENDING") @JsonAlias("JUSTIFICATIF_EN_ATTENTE") JUSTIFICATIF_EN_ATTENTE,
        @JsonProperty("JUSTIFIED") @JsonAlias("JUSTIFIEE") JUSTIFIEE,
        @JsonProperty("REJECTED") @JsonAlias("REFUSEE") REFUSEE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDateTime dateFin;

    @Column(nullable = false, length = 500)
    private String motif;

    @Column(length = 1000)
    private String justification;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Statut statut;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    protected Absence() {}

    public Absence(LocalDateTime dateDebut, LocalDateTime dateFin, String motif, Etudiant etudiant) {
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.motif = motif;
        this.etudiant = etudiant;
        this.statut = Statut.A_JUSTIFIER;
    }

    public void soumettreJustification(String justification) {
        if (statut != Statut.A_JUSTIFIER && statut != Statut.REFUSEE) {
            throw new IllegalStateException("This absence cannot be justified");
        }
        this.justification = justification;
        this.statut = Statut.JUSTIFICATIF_EN_ATTENTE;
    }

    public void examiner(Statut statut) {
        if (this.statut != Statut.JUSTIFICATIF_EN_ATTENTE) {
            throw new IllegalStateException("No justification is awaiting review");
        }
        if (statut != Statut.JUSTIFIEE && statut != Statut.REFUSEE) {
            throw new IllegalArgumentException("The decision must be JUSTIFIED or REJECTED");
        }
        this.statut = statut;
    }
}

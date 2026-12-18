package com.ecampus.api.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "note")
@Getter
public class Note {
    public enum TypeEvaluation {
        @JsonProperty("QUIZ") @JsonAlias("CONTROLE") CONTROLE,
        @JsonProperty("HOMEWORK") @JsonAlias("DEVOIR") DEVOIR,
        @JsonProperty("EXAM") @JsonAlias("EXAMEN") EXAMEN,
        @JsonProperty("PRACTICAL") @JsonAlias("TP") TP,
        ORAL,
        @JsonProperty("OTHER") @JsonAlias("AUTRE") AUTRE
    }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "note", nullable = false, precision = 5, scale = 2)
    private BigDecimal note;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_evaluation", nullable = false, length = 20)
    private TypeEvaluation typeEvaluation = TypeEvaluation.AUTRE;

    @Column(nullable = false, length = 12)
    private String periode = "INDETERMINEE";

    @Column(name = "date_enregistrement", nullable = false, updatable = false)
    private LocalDateTime dateEnregistrement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "matiere_id", nullable = false)
    private Matiere matiere;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseignant_id", nullable = false)
    private Enseignant enseignant;

    protected Note() {}

    public Note(BigDecimal note, Etudiant etudiant, Matiere matiere, Enseignant enseignant) {
        this.note = note;
        this.etudiant = etudiant;
        this.matiere = matiere;
        this.enseignant = enseignant;
    }

    public Note(BigDecimal note, TypeEvaluation typeEvaluation, String periode,
                Etudiant etudiant, Matiere matiere, Enseignant enseignant) {
        this(note, etudiant, matiere, enseignant);
        this.typeEvaluation = typeEvaluation;
        this.periode = periode;
    }

    @PrePersist
    void avantEnregistrement() {
        if (dateEnregistrement == null) dateEnregistrement = LocalDateTime.now();
    }
    public void setNote(BigDecimal note) { this.note = note; }
    public void setTypeEvaluation(TypeEvaluation typeEvaluation) { this.typeEvaluation = typeEvaluation; }
    public void setPeriode(String periode) { this.periode = periode; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    public void setMatiere(Matiere matiere) { this.matiere = matiere; }
    public void setEnseignant(Enseignant enseignant) { this.enseignant = enseignant; }
}

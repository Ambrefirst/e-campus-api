package com.ecampus.api.entity;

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
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "note")
public class Note {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "note", nullable = false, precision = 5, scale = 2)
    private BigDecimal note;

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

    @PrePersist
    void avantEnregistrement() {
        if (dateEnregistrement == null) dateEnregistrement = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public BigDecimal getNote() { return note; }
    public LocalDateTime getDateEnregistrement() { return dateEnregistrement; }
    public Etudiant getEtudiant() { return etudiant; }
    public Matiere getMatiere() { return matiere; }
    public Enseignant getEnseignant() { return enseignant; }
    public void setNote(BigDecimal note) { this.note = note; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    public void setMatiere(Matiere matiere) { this.matiere = matiere; }
    public void setEnseignant(Enseignant enseignant) { this.enseignant = enseignant; }
}

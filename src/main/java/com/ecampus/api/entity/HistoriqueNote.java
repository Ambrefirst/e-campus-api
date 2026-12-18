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
import lombok.Getter;

@Entity
@Table(name = "note_historique")
@Getter
public class HistoriqueNote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "note_id", nullable = false)
    private Note note;

    @Column(name = "ancienne_note", nullable = false, precision = 5, scale = 2)
    private BigDecimal ancienneNote;

    @Column(name = "nouvelle_note", nullable = false, precision = 5, scale = 2)
    private BigDecimal nouvelleNote;

    @Column(name = "date_modification", nullable = false, updatable = false)
    private LocalDateTime dateModification;

    @Column(name = "modifie_par", nullable = false, length = 150)
    private String modifiePar;

    protected HistoriqueNote() {}

    public HistoriqueNote(Note note, BigDecimal ancienneNote, BigDecimal nouvelleNote, String modifiePar) {
        this.note = note;
        this.ancienneNote = ancienneNote;
        this.nouvelleNote = nouvelleNote;
        this.modifiePar = modifiePar;
    }

    @PrePersist
    void avantEnregistrement() {
        if (dateModification == null) dateModification = LocalDateTime.now();
    }
}

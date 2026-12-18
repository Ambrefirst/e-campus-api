package com.ecampus.api.entity;

import lombok.Getter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "annonce")
@Getter
public class Annonce {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, length = 5000)
    private String contenu;

    @Column(name = "date_publication", nullable = false, updatable = false)
    private LocalDateTime datePublication;

    @Column(nullable = false)
    private boolean publiee;

    protected Annonce() {}

    public Annonce(String titre, String contenu, boolean publiee) {
        this.titre = titre;
        this.contenu = contenu;
        this.publiee = publiee;
    }

    @PrePersist
    void avantEnregistrement() {
        if (datePublication == null) datePublication = LocalDateTime.now();
    }
    public void modifier(String titre, String contenu, boolean publiee) {
        this.titre = titre;
        this.contenu = contenu;
        this.publiee = publiee;
    }
}

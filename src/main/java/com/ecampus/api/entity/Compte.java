package com.ecampus.api.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "compte")
@Getter
public class Compte {
    public enum Role {
        @JsonProperty("ADMINISTRATOR") @JsonAlias("ADMINISTRATEUR") ADMINISTRATEUR,
        @JsonProperty("TEACHER") @JsonAlias("ENSEIGNANT") ENSEIGNANT,
        @JsonProperty("STUDENT") @JsonAlias("ETUDIANT") ETUDIANT;

        public String securityRole() {
            return switch (this) {
                case ADMINISTRATEUR -> "ADMINISTRATOR";
                case ENSEIGNANT -> "TEACHER";
                case ETUDIANT -> "STUDENT";
            };
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 150)
    private String identifiant;

    @Column(name = "mot_de_passe_hash", nullable = false, length = 100)
    private String motDePasseHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @OneToOne
    @JoinColumn(name = "etudiant_id", unique = true)
    private Etudiant etudiant;

    @OneToOne
    @JoinColumn(name = "enseignant_id", unique = true)
    private Enseignant enseignant;

    protected Compte() {}

    public Compte(String identifiant, String motDePasseHash, Role role, Etudiant etudiant, Enseignant enseignant) {
        this.identifiant = identifiant;
        this.motDePasseHash = motDePasseHash;
        this.role = role;
        this.etudiant = etudiant;
        this.enseignant = enseignant;
    }
    public void modifier(Role role, String motDePasseHash, Etudiant etudiant, Enseignant enseignant) {
        this.role = role;
        if (motDePasseHash != null) this.motDePasseHash = motDePasseHash;
        this.etudiant = etudiant;
        this.enseignant = enseignant;
    }
}

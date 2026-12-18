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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "demande_document")
@Getter
public class DemandeDocument {
    public enum TypeDemande {
        @JsonProperty("CERTIFICATE") @JsonAlias("CERTIFICAT") CERTIFICAT,
        @JsonProperty("ENROLLMENT_CERTIFICATE") @JsonAlias("ATTESTATION") ATTESTATION,
        @JsonProperty("TRANSCRIPT") @JsonAlias("RELEVE") RELEVE,
        @JsonProperty("COMPLAINT") @JsonAlias("RECLAMATION") RECLAMATION,
        @JsonProperty("OTHER") @JsonAlias("AUTRE") AUTRE
    }

    public enum StatutDemande {
        @JsonProperty("PENDING") @JsonAlias("EN_ATTENTE") EN_ATTENTE,
        @JsonProperty("IN_PROGRESS") @JsonAlias("EN_COURS") EN_COURS,
        @JsonProperty("COMPLETED") @JsonAlias("TRAITEE") TRAITEE,
        @JsonProperty("REJECTED") @JsonAlias("REFUSEE") REFUSEE,
        @JsonProperty("CANCELLED") @JsonAlias("ANNULEE") ANNULEE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_demande", nullable = false, length = 20)
    private TypeDemande type;

    @Column(nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutDemande statut;

    @Column(name = "date_demande", nullable = false, updatable = false)
    private LocalDateTime dateDemande;

    @Column(name = "reponse_administration", length = 1000)
    private String reponseAdministration;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    protected DemandeDocument() {}

    public DemandeDocument(TypeDemande type, String description, Etudiant etudiant) {
        this.type = type;
        this.description = description;
        this.etudiant = etudiant;
        this.statut = StatutDemande.EN_ATTENTE;
    }

    @PrePersist
    void avantEnregistrement() {
        if (dateDemande == null) dateDemande = LocalDateTime.now();
    }
    public void annuler() { this.statut = StatutDemande.ANNULEE; }
    public void traiter(StatutDemande nouveauStatut, String reponse) {
        if (statut == StatutDemande.ANNULEE || statut == StatutDemande.TRAITEE || statut == StatutDemande.REFUSEE) {
            throw new IllegalStateException("This request has already been closed");
        }
        if (nouveauStatut != StatutDemande.EN_COURS && nouveauStatut != StatutDemande.TRAITEE
            && nouveauStatut != StatutDemande.REFUSEE) {
            throw new IllegalArgumentException("Status must be IN_PROGRESS, COMPLETED, or REJECTED");
        }
        this.statut = nouveauStatut;
        this.reponseAdministration = reponse;
    }
}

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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "frais_scolarite")
@Getter
public class FraisScolarite {
    public enum Statut {
        @JsonProperty("UNPAID") @JsonAlias("A_PAYER") A_PAYER,
        @JsonProperty("PAID") @JsonAlias("PAYE") PAYE,
        @JsonProperty("CANCELLED") @JsonAlias("ANNULE") ANNULE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 150)
    private String libelle;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 3)
    private String devise;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Statut statut;

    @Column(name = "date_paiement")
    private LocalDateTime datePaiement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    protected FraisScolarite() {}

    public FraisScolarite(String libelle, BigDecimal montant, String devise,
                          LocalDate dateEcheance, Etudiant etudiant) {
        this.libelle = libelle;
        this.montant = montant;
        this.devise = devise;
        this.dateEcheance = dateEcheance;
        this.etudiant = etudiant;
        this.statut = Statut.A_PAYER;
    }

    @PrePersist
    void avantEnregistrement() {
        if (statut == null) statut = Statut.A_PAYER;
    }

    public void enregistrerPaiement() {
        if (statut != Statut.A_PAYER) throw new IllegalStateException("This fee is not payable");
        statut = Statut.PAYE;
        datePaiement = LocalDateTime.now();
    }

    public void annuler() {
        if (statut == Statut.PAYE) throw new IllegalStateException("Paid fees cannot be cancelled");
        statut = Statut.ANNULE;
    }
}

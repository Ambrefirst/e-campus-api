package com.ecampus.api.entity;

import lombok.Getter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "etablissement")
@Getter
public class Etablissement {
    @Id
    private Integer id = 1;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 250)
    private String adresse;

    @Column(name = "adresse_mail", length = 150)
    private String adresseMail;

    @Column(length = 30)
    private String telephone;

    @Column(name = "site_web", length = 250)
    private String siteWeb;

    protected Etablissement() {}

    public Etablissement(String nom, String adresse, String adresseMail, String telephone, String siteWeb) {
        this.nom = nom;
        this.adresse = adresse;
        this.adresseMail = adresseMail;
        this.telephone = telephone;
        this.siteWeb = siteWeb;
    }
    public void modifier(String nom, String adresse, String adresseMail, String telephone, String siteWeb) {
        this.nom = nom;
        this.adresse = adresse;
        this.adresseMail = adresseMail;
        this.telephone = telephone;
        this.siteWeb = siteWeb;
    }
}

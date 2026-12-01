package com.ecampus.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "enseignant")
public class Enseignant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "prenom", nullable = false, length = 50)
    private String prenom;

    @Column(name = "nom", nullable = false, length = 50)
    private String nom;

    @Column(name = "adresse_mail", nullable = false, unique = true, length = 150)
    private String adresseMail;

    @ManyToMany
    @JoinTable(name = "enseignant_matiere",
        joinColumns = @JoinColumn(name = "enseignant_id"),
        inverseJoinColumns = @JoinColumn(name = "matiere_id"))
    private Set<Matiere> matieres = new LinkedHashSet<>();

    protected Enseignant() {}

    public Enseignant(String prenom, String nom, String adresseMail) {
        this.prenom = prenom;
        this.nom = nom;
        this.adresseMail = adresseMail;
    }

    public Integer getId() { return id; }
    public String getPrenom() { return prenom; }
    public String getNom() { return nom; }
    public String getAdresseMail() { return adresseMail; }
    public Set<Matiere> getMatieres() { return matieres; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setNom(String nom) { this.nom = nom; }
    public void setAdresseMail(String adresseMail) { this.adresseMail = adresseMail; }
    public void setMatieres(Set<Matiere> matieres) { this.matieres = matieres; }
}

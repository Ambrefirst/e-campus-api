package com.ecampus.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "matiere")
public class Matiere {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(nullable = false)
    private Integer coefficient;

    protected Matiere() {}

    public Matiere(String code, String nom, Integer coefficient) {
        this.code = code;
        this.nom = nom;
        this.coefficient = coefficient;
    }

    public Integer getId() { return id; }
    public String getCode() { return code; }
    public String getNom() { return nom; }
    public Integer getCoefficient() { return coefficient; }
    public void setCode(String code) { this.code = code; }
    public void setNom(String nom) { this.nom = nom; }
    public void setCoefficient(Integer coefficient) { this.coefficient = coefficient; }
}

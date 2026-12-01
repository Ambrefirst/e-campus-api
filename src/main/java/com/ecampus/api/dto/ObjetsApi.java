package com.ecampus.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class ObjetsApi {
    private ObjetsApi() {}

    public record EtudiantRequete(
        @NotBlank @Size(max = 50) String prenom,
        @NotBlank @Size(max = 50) String nom
    ) {}
    public record EtudiantReponse(Integer id, String prenom, String nom) {}

    public record MatiereRequete(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 100) String nom,
        @NotNull @Min(1) Integer coefficient
    ) {}
    public record MatiereReponse(Integer id, String code, String nom, Integer coefficient) {}

    public record EnseignantRequete(
        @NotBlank @Size(max = 50) String prenom,
        @NotBlank @Size(max = 50) String nom,
        @NotBlank @Email @Size(max = 150) String adresseMail,
        List<Integer> matieres
    ) {}
    public record EnseignantReponse(Integer id, String prenom, String nom, String adresseMail, List<MatiereReponse> matieres) {}

    public record NoteRequete(
        @NotNull @DecimalMin("0.0") @DecimalMax("20.0") BigDecimal note,
        @NotNull @Positive Integer etudiantId,
        @NotNull @Positive Integer matiereId,
        @NotNull @Positive Integer enseignantId
    ) {}
    public record NoteReponse(
        Integer id,
        BigDecimal note,
        LocalDateTime dateEnregistrement,
        EtudiantReponse etudiant,
        MatiereReponse matiere,
        EnseignantReponse enseignant
    ) {}

    public record ErreurApi(String message, String chemin, LocalDateTime horodatage) {}
}

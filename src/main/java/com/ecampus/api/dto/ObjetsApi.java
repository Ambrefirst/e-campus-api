package com.ecampus.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ecampus.api.entity.DemandeDocument.StatutDemande;
import com.ecampus.api.entity.DemandeDocument.TypeDemande;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.domain.Page;

public final class ObjetsApi {
    private ObjetsApi() {}

    public record EtudiantRequete(
        @JsonProperty("firstName") @JsonAlias("prenom") @NotBlank @Size(max = 50) String prenom,
        @JsonProperty("lastName") @JsonAlias("nom") @NotBlank @Size(max = 50) String nom,
        @JsonProperty("classId") @JsonAlias("classeId") @Positive Integer classeId
    ) {}
    public record EtudiantReponse(
        Integer id,
        @JsonProperty("firstName") String prenom,
        @JsonProperty("lastName") String nom
    ) {}

    public record MatiereRequete(
        @JsonProperty("code") @NotBlank @Size(max = 20) String code,
        @JsonProperty("name") @JsonAlias("nom") @NotBlank @Size(max = 100) String nom,
        @NotNull @Min(1) Integer coefficient
    ) {}
    public record MatiereReponse(
        Integer id, String code,
        @JsonProperty("name") String nom,
        Integer coefficient
    ) {}

    public record EnseignantRequete(
        @JsonProperty("firstName") @JsonAlias("prenom") @NotBlank @Size(max = 50) String prenom,
        @JsonProperty("lastName") @JsonAlias("nom") @NotBlank @Size(max = 50) String nom,
        @JsonProperty("email") @JsonAlias("adresseMail") @NotBlank @Email @Size(max = 150) String adresseMail,
        @JsonProperty("subjects") @JsonAlias("matieres") List<Integer> matieres
    ) {}
    public record EnseignantReponse(
        Integer id,
        @JsonProperty("firstName") String prenom,
        @JsonProperty("lastName") String nom,
        @JsonProperty("email") String adresseMail,
        @JsonProperty("subjects") List<MatiereReponse> matieres
    ) {}

    public record NoteRequete(
        @JsonProperty("score") @JsonAlias("note") @NotNull @DecimalMin("0.0") @DecimalMax("20.0") BigDecimal note,
        @JsonProperty("studentId") @JsonAlias("etudiantId") @NotNull @Positive Integer etudiantId,
        @JsonProperty("subjectId") @JsonAlias("matiereId") @NotNull @Positive Integer matiereId,
        @JsonProperty("teacherId") @JsonAlias("enseignantId") @NotNull @Positive Integer enseignantId,
        @JsonProperty("evaluationType") @JsonAlias("typeEvaluation") com.ecampus.api.entity.Note.TypeEvaluation typeEvaluation,
        @JsonProperty("term") @JsonAlias("periode") @Pattern(regexp = "(\\d{4}-\\d{4}-S[12]|UNSPECIFIED|INDETERMINEE)") String periode
    ) {}
    public record NoteReponse(
        Integer id,
        @JsonProperty("score") BigDecimal note,
        @JsonProperty("evaluationType") com.ecampus.api.entity.Note.TypeEvaluation typeEvaluation,
        @JsonProperty("term") String periode,
        @JsonProperty("recordedAt") LocalDateTime dateEnregistrement,
        @JsonProperty("student") EtudiantReponse etudiant,
        @JsonProperty("subject") MatiereReponse matiere,
        @JsonProperty("teacher") EnseignantReponse enseignant
    ) {}
    public record PageReponse<T>(
        @JsonProperty("content") List<T> contenu,
        int page,
        @JsonProperty("size") int taille,
        long totalElements,
        int totalPages,
        @JsonProperty("first") boolean premiere,
        @JsonProperty("last") boolean derniere
    ) {
        public static <T, R> PageReponse<R> depuis(Page<T> resultat, java.util.function.Function<T, R> convertir) {
            return new PageReponse<>(resultat.map(convertir).getContent(), resultat.getNumber(),
                resultat.getSize(), resultat.getTotalElements(), resultat.getTotalPages(),
                resultat.isFirst(), resultat.isLast());
        }
    }

    public record DemandeDocumentRequete(
        @JsonProperty("type") @NotNull TypeDemande type,
        @JsonProperty("description") @NotBlank @Size(max = 500) String description
    ) {}
    public record DemandeDocumentReponse(
        Integer id,
        TypeDemande type,
        String description,
        @JsonProperty("status") StatutDemande statut,
        @JsonProperty("requestedAt") LocalDateTime dateDemande,
        @JsonProperty("adminResponse") String reponseAdministration
    ) {}
    public record CompteRequete(
        @JsonProperty("username") @JsonAlias("identifiant") @NotBlank @Size(max = 150) String identifiant,
        @JsonProperty("password") @JsonAlias("motDePasse") @NotBlank @Size(min = 12, max = 72) String motDePasse,
        @NotNull com.ecampus.api.entity.Compte.Role role,
        @JsonProperty("studentId") @JsonAlias("etudiantId") Integer etudiantId,
        @JsonProperty("teacherId") @JsonAlias("enseignantId") Integer enseignantId
    ) {}
    public record CompteReponse(
        Integer id,
        @JsonProperty("username") String identifiant,
        com.ecampus.api.entity.Compte.Role role,
        @JsonProperty("studentId") Integer etudiantId,
        @JsonProperty("teacherId") Integer enseignantId
    ) {}
    public record CompteModificationRequete(
        @NotNull com.ecampus.api.entity.Compte.Role role,
        @JsonProperty("password") @JsonAlias("motDePasse") @Size(min = 12, max = 72) String motDePasse,
        @JsonProperty("studentId") @JsonAlias("etudiantId") Integer etudiantId,
        @JsonProperty("teacherId") @JsonAlias("enseignantId") Integer enseignantId
    ) {}
    public record ConnexionRequete(
        @JsonProperty("username") @JsonAlias("identifiant") @NotBlank @Size(max = 150) String identifiant,
        @JsonProperty("password") @JsonAlias("motDePasse") @NotBlank @Size(max = 72) String motDePasse
    ) {}
    public record JetonReponse(
        String accessToken,
        @JsonProperty("tokenType") String type,
        @JsonProperty("expiresAt") Instant expiration
    ) {}
    public record NoteEnseignantRequete(
        @JsonProperty("score") @JsonAlias("note") @NotNull @DecimalMin("0.0") @DecimalMax("20.0") BigDecimal note,
        @JsonProperty("studentId") @JsonAlias("etudiantId") @NotNull @Positive Integer etudiantId,
        @JsonProperty("subjectId") @JsonAlias("matiereId") @NotNull @Positive Integer matiereId,
        @JsonProperty("evaluationType") @JsonAlias("typeEvaluation") com.ecampus.api.entity.Note.TypeEvaluation typeEvaluation,
        @JsonProperty("term") @JsonAlias("periode") @Pattern(regexp = "(\\d{4}-\\d{4}-S[12]|UNSPECIFIED|INDETERMINEE)") String periode
    ) {}
    public record HistoriqueNoteReponse(
        Integer id,
        @JsonProperty("previousScore") BigDecimal ancienneNote,
        @JsonProperty("newScore") BigDecimal nouvelleNote,
        @JsonProperty("changedAt") LocalDateTime dateModification,
        @JsonProperty("changedBy") String modifiePar
    ) {}
    public record DemandeTraitementRequete(
        @JsonProperty("status") @JsonAlias("statut") @NotNull StatutDemande statut,
        @JsonProperty("adminResponse") @JsonAlias("reponseAdministration") @Size(max = 1000) String reponseAdministration
    ) {}
    public record ClasseRequete(
        @NotBlank @Size(max = 30) String code,
        @JsonProperty("name") @JsonAlias("nom") @NotBlank @Size(max = 100) String nom,
        @JsonProperty("academicYear") @JsonAlias("anneeScolaire") @NotBlank @Size(min = 9, max = 9) String anneeScolaire
    ) {}
    public record ClasseReponse(
        Integer id, String code,
        @JsonProperty("name") String nom,
        @JsonProperty("academicYear") String anneeScolaire
    ) {}
    public record AffectationClasseRequete(
        @JsonProperty("classId") @JsonAlias("classeId") @NotNull @Positive Integer classeId
    ) {}
    public record SeanceRequete(
        @JsonProperty("day") @JsonAlias("jour") @NotNull DayOfWeek jour,
        @JsonProperty("startTime") @JsonAlias("heureDebut") @NotNull LocalTime heureDebut,
        @JsonProperty("endTime") @JsonAlias("heureFin") @NotNull LocalTime heureFin,
        @JsonProperty("room") @JsonAlias("salle") @NotBlank @Size(max = 50) String salle,
        @JsonProperty("classId") @JsonAlias("classeId") @NotNull @Positive Integer classeId,
        @JsonProperty("subjectId") @JsonAlias("matiereId") @NotNull @Positive Integer matiereId,
        @JsonProperty("teacherId") @JsonAlias("enseignantId") @NotNull @Positive Integer enseignantId
    ) {}
    public record SeanceReponse(
        Integer id,
        @JsonProperty("day") DayOfWeek jour,
        @JsonProperty("startTime") LocalTime heureDebut,
        @JsonProperty("endTime") LocalTime heureFin,
        @JsonProperty("room") String salle,
        @JsonProperty("classGroup") ClasseReponse classe,
        @JsonProperty("subject") MatiereReponse matiere,
        @JsonProperty("teacher") EnseignantReponse enseignant
    ) {}
    public record AnnonceRequete(
        @JsonProperty("title") @JsonAlias("titre") @NotBlank @Size(max = 150) String titre,
        @JsonProperty("content") @JsonAlias("contenu") @NotBlank @Size(max = 5000) String contenu,
        @JsonProperty("published") @JsonAlias("publiee") boolean publiee
    ) {}
    public record AnnonceReponse(
        Integer id,
        @JsonProperty("title") String titre,
        @JsonProperty("content") String contenu,
        @JsonProperty("publishedAt") LocalDateTime datePublication,
        @JsonProperty("published") boolean publiee
    ) {}
    public record NotificationReponse(
        Integer id,
        @JsonProperty("title") String titre,
        @JsonProperty("content") String contenu,
        @JsonProperty("createdAt") LocalDateTime dateCreation,
        @JsonProperty("read") boolean lue
    ) {}
    public record EtablissementRequete(
        @JsonProperty("name") @JsonAlias("nom") @NotBlank @Size(max = 150) String nom,
        @JsonProperty("address") @JsonAlias("adresse") @Size(max = 250) String adresse,
        @JsonProperty("email") @JsonAlias("adresseMail") @Email @Size(max = 150) String adresseMail,
        @JsonProperty("phone") @JsonAlias("telephone") @Size(max = 30) String telephone,
        @JsonProperty("website") @JsonAlias("siteWeb") @Size(max = 250) String siteWeb
    ) {}
    public record EtablissementReponse(
        @JsonProperty("name") String nom,
        @JsonProperty("address") String adresse,
        @JsonProperty("email") String adresseMail,
        @JsonProperty("phone") String telephone,
        @JsonProperty("website") String siteWeb
    ) {}
    public record ProfilEtudiantReponse(
        @JsonProperty("student") EtudiantReponse etudiant,
        @JsonProperty("classGroup") ClasseReponse classe,
        @JsonProperty("grades") List<NoteReponse> notes,
        @JsonProperty("average") BigDecimal moyenne
    ) {}
    public record ProfilEnseignantReponse(@JsonProperty("teacher") EnseignantReponse enseignant) {}
    public record IdentiteCompteReponse(
        @JsonProperty("username") String identifiant,
        com.ecampus.api.entity.Compte.Role role
    ) {}
    public record AbsenceRequete(
        @JsonProperty("startAt") @JsonAlias("dateDebut") @NotNull LocalDateTime dateDebut,
        @JsonProperty("endAt") @JsonAlias("dateFin") @NotNull LocalDateTime dateFin,
        @JsonProperty("reason") @JsonAlias("motif") @NotBlank @Size(max = 500) String motif,
        @JsonProperty("studentId") @JsonAlias("etudiantId") @NotNull @Positive Integer etudiantId
    ) {}
    public record AbsenceEtudiantRequete(
        @JsonProperty("startAt") @JsonAlias("dateDebut") @NotNull LocalDateTime dateDebut,
        @JsonProperty("endAt") @JsonAlias("dateFin") @NotNull LocalDateTime dateFin,
        @JsonProperty("reason") @JsonAlias("motif") @NotBlank @Size(max = 500) String motif
    ) {}
    public record JustificationAbsenceRequete(
        @JsonProperty("justification") @NotBlank @Size(max = 1000) String justification
    ) {}
    public record ExamenAbsenceRequete(
        @JsonProperty("status") @JsonAlias("statut") @NotNull com.ecampus.api.entity.Absence.Statut statut
    ) {}
    public record AbsenceReponse(
        Integer id,
        @JsonProperty("startAt") LocalDateTime dateDebut,
        @JsonProperty("endAt") LocalDateTime dateFin,
        @JsonProperty("reason") String motif,
        String justification,
        @JsonProperty("status") com.ecampus.api.entity.Absence.Statut statut,
        @JsonProperty("studentId") Integer etudiantId
    ) {}
    public record FraisScolariteRequete(
        @JsonProperty("label") @JsonAlias("libelle") @NotBlank @Size(max = 150) String libelle,
        @JsonProperty("amount") @JsonAlias("montant") @NotNull @DecimalMin(value = "0.01") BigDecimal montant,
        @JsonProperty("currency") @JsonAlias("devise") @NotBlank @Size(min = 3, max = 3) String devise,
        @JsonProperty("dueDate") @JsonAlias("dateEcheance") LocalDate dateEcheance,
        @JsonProperty("studentId") @JsonAlias("etudiantId") @NotNull @Positive Integer etudiantId
    ) {}
    public record FraisScolariteReponse(
        Integer id,
        @JsonProperty("label") String libelle,
        @JsonProperty("amount") BigDecimal montant,
        @JsonProperty("currency") String devise,
        @JsonProperty("dueDate") LocalDate dateEcheance,
        @JsonProperty("status") com.ecampus.api.entity.FraisScolarite.Statut statut,
        @JsonProperty("paidAt") LocalDateTime datePaiement,
        @JsonProperty("studentId") Integer etudiantId
    ) {}

    public record ErreurApi(
        String message,
        @JsonProperty("path") String chemin,
        @JsonProperty("timestamp") LocalDateTime horodatage
    ) {}
}

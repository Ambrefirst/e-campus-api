package com.ecampus.api.service;

import com.ecampus.api.dto.ObjetsApi.*;
import com.ecampus.api.entity.*;
import com.ecampus.api.repository.*;
import tools.jackson.databind.JsonNode;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class ServiceScolaire {
    private final EtudiantRepository etudiants;
    private final MatiereRepository matieres;
    private final EnseignantRepository enseignants;
    private final NoteRepository notes;
    private final DemandeDocumentRepository demandesDocuments;
    private final ClasseRepository classes;
    private final CompteRepository comptes;
    private final HistoriqueNoteRepository historiquesNotes;
    private final GestionScolaireService gestionScolaireService;

    public ServiceScolaire(EtudiantRepository etudiants, MatiereRepository matieres,
                           EnseignantRepository enseignants, NoteRepository notes,
                           DemandeDocumentRepository demandesDocuments, ClasseRepository classes,
                           CompteRepository comptes, HistoriqueNoteRepository historiquesNotes,
                           GestionScolaireService gestionScolaireService) {
        this.etudiants = etudiants;
        this.matieres = matieres;
        this.enseignants = enseignants;
        this.notes = notes;
        this.demandesDocuments = demandesDocuments;
        this.classes = classes;
        this.comptes = comptes;
        this.historiquesNotes = historiquesNotes;
        this.gestionScolaireService = gestionScolaireService;
    }

    public List<EtudiantReponse> listerEtudiants() { return etudiants.findAll().stream().map(this::versReponse).toList(); }
    public PageReponse<EtudiantReponse> listerEtudiantsPage(int page, int taille, String recherche) {
        var pageable = pageable(page, taille);
        var resultat = recherche == null || recherche.isBlank()
            ? etudiants.findAll(pageable)
            : etudiants.findByPrenomContainingIgnoreCaseOrNomContainingIgnoreCase(
                recherche.trim(), recherche.trim(), pageable);
        return PageReponse.depuis(resultat, this::versReponse);
    }
    public EtudiantReponse obtenirEtudiant(int id) { return versReponse(trouverEtudiant(id)); }
    public List<NoteReponse> notesEtudiant(int etudiantId) {
        trouverEtudiant(etudiantId);
        return notes.findByEtudiantIdOrderByDateEnregistrementDesc(etudiantId)
            .stream().map(this::versReponse).toList();
    }
    public List<NoteReponse> notesEnseignant(String identifiant) {
        Enseignant enseignant = compteEnseignant(identifiant);
        return notes.findByEnseignantIdOrderByDateEnregistrementDesc(enseignant.getId())
            .stream().map(this::versReponse).toList();
    }
    public ProfilEnseignantReponse profilEnseignant(String identifiant) {
        Enseignant enseignant = compteEnseignant(identifiant);
        EnseignantReponse details = new EnseignantReponse(enseignant.getId(), enseignant.getPrenom(),
            enseignant.getNom(), enseignant.getAdresseMail(),
            enseignant.getMatieres().stream().map(this::versReponse).toList());
        return new ProfilEnseignantReponse(details);
    }
    public List<SeanceReponse> emploiDuTempsEnseignant(String identifiant) {
        return gestionScolaireService.emploiDuTempsEnseignant(compteEnseignant(identifiant).getId());
    }
    public NoteReponse creerNoteEnseignant(String identifiant, NoteEnseignantRequete requete) {
        Enseignant enseignant = compteEnseignant(identifiant);
        Matiere matiere = trouverMatiere(requete.matiereId());
        if (enseignant.getMatieres().stream().noneMatch(m -> m.getId().equals(matiere.getId()))) {
            throw new org.springframework.security.access.AccessDeniedException("This subject is not assigned to you");
        }
        Note note = new Note(requete.note(), typeEvaluation(requete.typeEvaluation()),
            periode(requete.periode()), trouverEtudiant(requete.etudiantId()), matiere, enseignant);
        return versReponse(notes.save(note));
    }
    public NoteReponse modifierNoteEnseignant(String identifiant, int noteId, BigDecimal valeur) {
        Enseignant enseignant = compteEnseignant(identifiant);
        Note note = notes.findById(noteId).orElseThrow(() -> introuvable("note", noteId));
        if (!note.getEnseignant().getId().equals(enseignant.getId())
            || enseignant.getMatieres().stream().noneMatch(m -> m.getId().equals(note.getMatiere().getId()))) {
            throw new org.springframework.security.access.AccessDeniedException("This grade is not assigned to you");
        }
        if (valeur == null || valeur.compareTo(BigDecimal.ZERO) < 0
            || valeur.compareTo(BigDecimal.valueOf(20)) > 0) {
            throw new IllegalArgumentException("Score must be between 0 and 20");
        }
        enregistrerModificationNote(note, valeur, identifiant);
        note.setNote(valeur);
        return versReponse(notes.save(note));
    }
    public EtudiantReponse creerEtudiant(EtudiantRequete requete) {
        Etudiant etudiant = new Etudiant(requete.prenom().trim(), requete.nom().trim());
        if (requete.classeId() != null) etudiant.setClasse(trouverClasse(requete.classeId()));
        return versReponse(etudiants.save(etudiant));
    }
    public EtudiantReponse remplacerEtudiant(int id, EtudiantRequete requete) {
        Etudiant etudiant = trouverEtudiant(id);
        etudiant.setPrenom(requete.prenom().trim()); etudiant.setNom(requete.nom().trim());
        etudiant.setClasse(requete.classeId() == null ? null : trouverClasse(requete.classeId()));
        return versReponse(etudiants.save(etudiant));
    }
    public EtudiantReponse modifierPartiellementEtudiant(int id, JsonNode patch) {
        Etudiant etudiant = trouverEtudiant(id);
        String prenom = champPatch(patch, "firstName", "prenom");
        String nom = champPatch(patch, "lastName", "nom");
        String classe = champPatch(patch, "classId", "classeId");
        if (prenom != null) etudiant.setPrenom(texte(patch, prenom));
        if (nom != null) etudiant.setNom(texte(patch, nom));
        if (classe != null) {
            if (patch.get(classe).isNull()) {
                etudiant.setClasse(null);
            } else {
                etudiant.setClasse(trouverClasse(identifiantPositif(patch, classe)));
            }
        }
        return versReponse(etudiants.save(etudiant));
    }
    public void supprimerEtudiant(int id) { etudiants.delete(trouverEtudiant(id)); }

    public List<DemandeDocumentReponse> listerDemandesEtudiant(int etudiantId) {
        trouverEtudiant(etudiantId);
        return demandesDocuments.findByEtudiantIdOrderByDateDemandeDesc(etudiantId)
            .stream().map(this::versReponse).toList();
    }
    public List<DemandeDocumentReponse> demandesEtudiant(int etudiantId) {
        return listerDemandesEtudiant(etudiantId);
    }
    public DemandeDocumentReponse creerDemandeDocument(int etudiantId, DemandeDocumentRequete requete) {
        DemandeDocument demande = new DemandeDocument(
            requete.type(), requete.description().trim(), trouverEtudiant(etudiantId));
        return versReponse(demandesDocuments.save(demande));
    }
    public DemandeDocumentReponse obtenirDemandeDocument(int etudiantId, int demandeId) {
        return versReponse(trouverDemandeDocument(etudiantId, demandeId));
    }
    public void annulerDemandeDocument(int etudiantId, int demandeId) {
        DemandeDocument demande = trouverDemandeDocument(etudiantId, demandeId);
        if (demande.getStatut() != DemandeDocument.StatutDemande.EN_ATTENTE
            && demande.getStatut() != DemandeDocument.StatutDemande.EN_COURS) {
            throw new IllegalStateException("Only an unprocessed request can be cancelled");
        }
        demande.annuler();
        demandesDocuments.save(demande);
    }
    public List<DemandeDocumentReponse> listerToutesDemandes() {
        return demandesDocuments.findAllByOrderByDateDemandeDesc().stream().map(this::versReponse).toList();
    }
    public DemandeDocumentReponse traiterDemandeDocument(int demandeId, DemandeTraitementRequete requete) {
        DemandeDocument demande = demandesDocuments.findById(demandeId)
            .orElseThrow(() -> introuvable("document request", demandeId));
        demande.traiter(requete.statut(), requete.reponseAdministration());
        return versReponse(demandesDocuments.save(demande));
    }

    public List<MatiereReponse> listerMatieres() { return matieres.findAll().stream().map(this::versReponse).toList(); }
    public PageReponse<MatiereReponse> listerMatieresPage(int page, int taille, String recherche) {
        var pageable = pageable(page, taille);
        var resultat = recherche == null || recherche.isBlank()
            ? matieres.findAll(pageable)
            : matieres.findByCodeContainingIgnoreCaseOrNomContainingIgnoreCase(
                recherche.trim(), recherche.trim(), pageable);
        return PageReponse.depuis(resultat, this::versReponse);
    }
    public MatiereReponse obtenirMatiere(int id) { return versReponse(trouverMatiere(id)); }
    public MatiereReponse creerMatiere(MatiereRequete requete) {
        return versReponse(matieres.save(new Matiere(requete.code().trim(), requete.nom().trim(), requete.coefficient())));
    }
    public MatiereReponse remplacerMatiere(int id, MatiereRequete requete) {
        Matiere matiere = trouverMatiere(id);
        matiere.setCode(requete.code().trim()); matiere.setNom(requete.nom().trim()); matiere.setCoefficient(requete.coefficient());
        return versReponse(matieres.save(matiere));
    }
    public MatiereReponse modifierPartiellementMatiere(int id, JsonNode patch) {
        Matiere matiere = trouverMatiere(id);
        if (patch.has("code")) matiere.setCode(texte(patch, "code"));
        String nom = champPatch(patch, "name", "nom");
        if (nom != null) matiere.setNom(texte(patch, nom));
        if (patch.has("coefficient")) matiere.setCoefficient(entierPositif(patch, "coefficient"));
        return versReponse(matieres.save(matiere));
    }
    public void supprimerMatiere(int id) { matieres.delete(trouverMatiere(id)); }

    public List<EnseignantReponse> listerEnseignants() { return enseignants.findAll().stream().map(this::versReponse).toList(); }
    public PageReponse<EnseignantReponse> listerEnseignantsPage(int page, int taille, String recherche) {
        var pageable = pageable(page, taille);
        String terme = recherche == null ? "" : recherche.trim();
        var resultat = terme.isBlank()
            ? enseignants.findAll(pageable)
            : enseignants.findByPrenomContainingIgnoreCaseOrNomContainingIgnoreCaseOrAdresseMailContainingIgnoreCase(
                terme, terme, terme, pageable);
        return PageReponse.depuis(resultat, this::versReponse);
    }
    public EnseignantReponse obtenirEnseignant(int id) { return versReponse(trouverEnseignant(id)); }
    public EnseignantReponse creerEnseignant(EnseignantRequete requete) {
        Enseignant enseignant = new Enseignant(requete.prenom().trim(), requete.nom().trim(), requete.adresseMail().trim());
        enseignant.setMatieres(resoudreMatieres(requete.matieres()));
        return versReponse(enseignants.save(enseignant));
    }
    public EnseignantReponse remplacerEnseignant(int id, EnseignantRequete requete) {
        Enseignant enseignant = trouverEnseignant(id);
        enseignant.setPrenom(requete.prenom().trim()); enseignant.setNom(requete.nom().trim());
        enseignant.setAdresseMail(requete.adresseMail().trim()); enseignant.setMatieres(resoudreMatieres(requete.matieres()));
        return versReponse(enseignants.save(enseignant));
    }
    public EnseignantReponse modifierPartiellementEnseignant(int id, JsonNode patch) {
        Enseignant enseignant = trouverEnseignant(id);
        String prenom = champPatch(patch, "firstName", "prenom");
        String nom = champPatch(patch, "lastName", "nom");
        String email = champPatch(patch, "email", "adresseMail");
        String matieres = champPatch(patch, "subjects", "matieres");
        if (prenom != null) enseignant.setPrenom(texte(patch, prenom));
        if (nom != null) enseignant.setNom(texte(patch, nom));
        if (email != null) enseignant.setAdresseMail(texte(patch, email));
        if (matieres != null) enseignant.setMatieres(resoudreMatieres(listeIdentifiants(patch, matieres)));
        return versReponse(enseignants.save(enseignant));
    }
    public void supprimerEnseignant(int id) { enseignants.delete(trouverEnseignant(id)); }

    public List<NoteReponse> listerNotes() { return notes.findAll().stream().map(this::versReponse).toList(); }
    public PageReponse<NoteReponse> listerNotesPage(int page, int taille, String recherche) {
        var pageable = pageable(page, taille);
        String terme = recherche == null ? "" : recherche.trim();
        var resultat = terme.isBlank()
            ? notes.findAll(pageable)
            : notes.findByEtudiant_PrenomContainingIgnoreCaseOrEtudiant_NomContainingIgnoreCaseOrMatiere_NomContainingIgnoreCase(
                terme, terme, terme, pageable);
        return PageReponse.depuis(resultat, this::versReponse);
    }
    public NoteReponse obtenirNote(int id) { return versReponse(trouverNote(id)); }
    public NoteReponse creerNote(NoteRequete requete) {
        Note note = new Note(requete.note(), typeEvaluation(requete.typeEvaluation()),
            periode(requete.periode()), trouverEtudiant(requete.etudiantId()),
            trouverMatiere(requete.matiereId()), trouverEnseignant(requete.enseignantId()));
        return versReponse(notes.save(note));
    }
    public NoteReponse remplacerNote(int id, NoteRequete requete, String modifiePar) {
        Note note = trouverNote(id);
        enregistrerModificationNote(note, requete.note(), modifiePar);
        note.setNote(requete.note()); note.setEtudiant(trouverEtudiant(requete.etudiantId()));
        note.setMatiere(trouverMatiere(requete.matiereId())); note.setEnseignant(trouverEnseignant(requete.enseignantId()));
        note.setTypeEvaluation(typeEvaluation(requete.typeEvaluation()));
        note.setPeriode(periode(requete.periode()));
        return versReponse(notes.save(note));
    }
    public NoteReponse modifierPartiellementNote(int id, JsonNode patch, String modifiePar) {
        Note note = trouverNote(id);
        String noteField = champPatch(patch, "score", "note");
        if (noteField != null) {
            BigDecimal nouvelleNote;
            try { nouvelleNote = new BigDecimal(patch.get(noteField).asText()); }
            catch (Exception e) { throw new IllegalArgumentException("score must be a number"); }
            if (nouvelleNote.compareTo(BigDecimal.ZERO) < 0 || nouvelleNote.compareTo(BigDecimal.valueOf(20)) > 0)
                throw new IllegalArgumentException("score must be between 0 and 20");
            enregistrerModificationNote(note, nouvelleNote, modifiePar);
            note.setNote(nouvelleNote);
        }
        String etudiantId = champPatch(patch, "studentId", "etudiantId");
        String matiereId = champPatch(patch, "subjectId", "matiereId");
        String enseignantId = champPatch(patch, "teacherId", "enseignantId");
        String typeEvaluation = champPatch(patch, "evaluationType", "typeEvaluation");
        String periode = champPatch(patch, "term", "periode");
        if (etudiantId != null) note.setEtudiant(trouverEtudiant(identifiantPositif(patch, etudiantId)));
        if (matiereId != null) note.setMatiere(trouverMatiere(identifiantPositif(patch, matiereId)));
        if (enseignantId != null) note.setEnseignant(trouverEnseignant(identifiantPositif(patch, enseignantId)));
        if (typeEvaluation != null) {
            try {
                note.setTypeEvaluation(typeEvaluation(texte(patch, typeEvaluation)));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("evaluationType is not recognized");
            }
        }
        if (periode != null) note.setPeriode(validerPeriode(texte(patch, periode)));
        return versReponse(notes.save(note));
    }

    private String champPatch(JsonNode patch, String nomAnglais, String nomFrancais) {
        if (patch.has(nomAnglais)) return nomAnglais;
        return patch.has(nomFrancais) ? nomFrancais : null;
    }

    private Note.TypeEvaluation typeEvaluation(String valeur) {
        return switch (valeur) {
            case "QUIZ" -> Note.TypeEvaluation.CONTROLE;
            case "HOMEWORK" -> Note.TypeEvaluation.DEVOIR;
            case "EXAM" -> Note.TypeEvaluation.EXAMEN;
            case "PRACTICAL" -> Note.TypeEvaluation.TP;
            case "OTHER" -> Note.TypeEvaluation.AUTRE;
            default -> Note.TypeEvaluation.valueOf(valeur);
        };
    }

    public List<HistoriqueNoteReponse> historiqueNote(int noteId) {
        trouverNote(noteId);
        return historiquesNotes.findByNoteIdOrderByDateModificationDesc(noteId)
            .stream().map(this::versReponse).toList();
    }

    public List<HistoriqueNoteReponse> historiqueNoteEnseignant(String identifiant, int noteId) {
        Enseignant enseignant = compteEnseignant(identifiant);
        Note note = trouverNote(noteId);
        if (!note.getEnseignant().getId().equals(enseignant.getId())
            || enseignant.getMatieres().stream().noneMatch(m -> m.getId().equals(note.getMatiere().getId()))) {
            throw introuvable("note", noteId);
        }
        return historiquesNotes.findByNoteIdOrderByDateModificationDesc(noteId)
            .stream().map(this::versReponse).toList();
    }

    private void enregistrerModificationNote(Note note, BigDecimal nouvelleNote, String modifiePar) {
        if (note.getNote().compareTo(nouvelleNote) != 0) {
            historiquesNotes.save(new HistoriqueNote(note, note.getNote(), nouvelleNote, modifiePar));
        }
    }

    private Note.TypeEvaluation typeEvaluation(Note.TypeEvaluation type) {
        return type == null ? Note.TypeEvaluation.AUTRE : type;
    }

    private String periode(String periode) {
        return periode == null || periode.equals("UNSPECIFIED") || periode.equals("INDETERMINEE")
            ? "INDETERMINEE" : validerPeriode(periode);
    }

    private String validerPeriode(String periode) {
        if (periode.equals("UNSPECIFIED") || periode.equals("INDETERMINEE")) return "INDETERMINEE";
        if (!periode.matches("\\d{4}-\\d{4}-S[12]")) {
            throw new IllegalArgumentException("term must use the format YYYY-YYYY-S1 or YYYY-YYYY-S2");
        }
        return periode;
    }
    public void supprimerNote(int id) { notes.delete(trouverNote(id)); }

    private Etudiant trouverEtudiant(Integer id) { return etudiants.findById(id).orElseThrow(() -> introuvable("student", id)); }
    private Classe trouverClasse(Integer id) { return classes.findById(id).orElseThrow(() -> introuvable("class", id)); }
    private Enseignant compteEnseignant(String identifiant) {
        Compte compte = comptes.findByIdentifiant(identifiant)
            .orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("A teacher account is required"));
        if (compte.getRole() != Compte.Role.ENSEIGNANT || compte.getEnseignant() == null) {
            throw new org.springframework.security.access.AccessDeniedException("A teacher account is required");
        }
        return compte.getEnseignant();
    }
    private Matiere trouverMatiere(Integer id) { return matieres.findById(id).orElseThrow(() -> introuvable("subject", id)); }
    private Enseignant trouverEnseignant(Integer id) { return enseignants.findById(id).orElseThrow(() -> introuvable("teacher", id)); }
    private Note trouverNote(Integer id) { return notes.findById(id).orElseThrow(() -> introuvable("note", id)); }
    private DemandeDocument trouverDemandeDocument(Integer etudiantId, Integer demandeId) {
        trouverEtudiant(etudiantId);
        DemandeDocument demande = demandesDocuments.findById(demandeId)
            .orElseThrow(() -> introuvable("document request", demandeId));
        if (!demande.getEtudiant().getId().equals(etudiantId)) {
            throw introuvable("document request", demandeId);
        }
        return demande;
    }
    private Set<Matiere> resoudreMatieres(List<Integer> identifiants) {
        Set<Matiere> resultat = new LinkedHashSet<>();
        if (identifiants != null) for (Integer id : identifiants) resultat.add(trouverMatiere(id));
        return resultat;
    }
    private List<Integer> listeIdentifiants(JsonNode objet, String champ) {
        JsonNode valeurs = objet.get(champ);
        if (!valeurs.isArray()) throw new IllegalArgumentException(champ + " must be an array of IDs");
        List<Integer> resultat = new ArrayList<>();
        valeurs.forEach(valeur -> {
            if (!valeur.canConvertToInt() || valeur.asInt() < 1) throw new IllegalArgumentException("Each subject ID must be a positive integer");
            resultat.add(valeur.asInt());
        });
        return resultat;
    }
    private EtudiantReponse versReponse(Etudiant e) { return new EtudiantReponse(e.getId(), e.getPrenom(), e.getNom()); }
    private MatiereReponse versReponse(Matiere m) { return new MatiereReponse(m.getId(), m.getCode(), m.getNom(), m.getCoefficient()); }
    private DemandeDocumentReponse versReponse(DemandeDocument d) {
        return new DemandeDocumentReponse(d.getId(), d.getType(), d.getDescription(), d.getStatut(),
            d.getDateDemande(), d.getReponseAdministration());
    }
    private EnseignantReponse versReponse(Enseignant e) {
        return new EnseignantReponse(e.getId(), e.getPrenom(), e.getNom(), e.getAdresseMail(), e.getMatieres().stream().map(this::versReponse).toList());
    }
    private NoteReponse versReponse(Note n) {
        String periode = "INDETERMINEE".equals(n.getPeriode()) ? "UNSPECIFIED" : n.getPeriode();
        return new NoteReponse(n.getId(), n.getNote(), n.getTypeEvaluation(), periode,
            n.getDateEnregistrement(), versReponse(n.getEtudiant()), versReponse(n.getMatiere()),
            versReponse(n.getEnseignant()));
    }
    private HistoriqueNoteReponse versReponse(HistoriqueNote historique) {
        return new HistoriqueNoteReponse(historique.getId(), historique.getAncienneNote(),
            historique.getNouvelleNote(), historique.getDateModification(), historique.getModifiePar());
    }
    private RuntimeException introuvable(String type, Integer id) { return new NoSuchElementException(type + " not found: " + id); }
    private org.springframework.data.domain.Pageable pageable(int page, int taille) {
        if (page < 0 || taille < 1 || taille > 100) {
            throw new IllegalArgumentException("page must be non-negative and size must be between 1 and 100");
        }
        return PageRequest.of(page, taille, Sort.by(Sort.Direction.ASC, "id"));
    }
    private String texte(JsonNode objet, String champ) {
        JsonNode valeur = objet.get(champ);
        if (valeur == null || !valeur.isTextual() || valeur.asText().isBlank()) throw new IllegalArgumentException(champ + " must not be blank");
        return valeur.asText().trim();
    }
    private int entierPositif(JsonNode objet, String champ) {
        JsonNode valeur = objet.get(champ);
        if (valeur == null || !valeur.canConvertToInt() || valeur.asInt() < 1) throw new IllegalArgumentException(champ + " must be a positive integer");
        return valeur.asInt();
    }
    private int identifiantPositif(JsonNode objet, String champ) { return entierPositif(objet, champ); }
}

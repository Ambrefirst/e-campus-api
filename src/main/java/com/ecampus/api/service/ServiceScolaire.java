package com.ecampus.api.service;

import com.ecampus.api.dto.ObjetsApi.*;
import com.ecampus.api.entity.*;
import com.ecampus.api.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class ServiceScolaire {
    private final EtudiantRepository etudiants;
    private final MatiereRepository matieres;
    private final EnseignantRepository enseignants;
    private final NoteRepository notes;

    public ServiceScolaire(EtudiantRepository etudiants, MatiereRepository matieres,
                           EnseignantRepository enseignants, NoteRepository notes) {
        this.etudiants = etudiants;
        this.matieres = matieres;
        this.enseignants = enseignants;
        this.notes = notes;
    }

    public List<EtudiantReponse> listerEtudiants() { return etudiants.findAll().stream().map(this::versReponse).toList(); }
    public EtudiantReponse obtenirEtudiant(int id) { return versReponse(trouverEtudiant(id)); }
    public EtudiantReponse creerEtudiant(EtudiantRequete requete) {
        return versReponse(etudiants.save(new Etudiant(requete.prenom().trim(), requete.nom().trim())));
    }
    public EtudiantReponse remplacerEtudiant(int id, EtudiantRequete requete) {
        Etudiant etudiant = trouverEtudiant(id);
        etudiant.setPrenom(requete.prenom().trim()); etudiant.setNom(requete.nom().trim());
        return versReponse(etudiants.save(etudiant));
    }
    public EtudiantReponse modifierPartiellementEtudiant(int id, JsonNode patch) {
        Etudiant etudiant = trouverEtudiant(id);
        if (patch.has("prenom")) etudiant.setPrenom(texte(patch, "prenom"));
        if (patch.has("nom")) etudiant.setNom(texte(patch, "nom"));
        return versReponse(etudiants.save(etudiant));
    }
    public void supprimerEtudiant(int id) { etudiants.delete(trouverEtudiant(id)); }

    public List<MatiereReponse> listerMatieres() { return matieres.findAll().stream().map(this::versReponse).toList(); }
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
        if (patch.has("nom")) matiere.setNom(texte(patch, "nom"));
        if (patch.has("coefficient")) matiere.setCoefficient(entierPositif(patch, "coefficient"));
        return versReponse(matieres.save(matiere));
    }
    public void supprimerMatiere(int id) { matieres.delete(trouverMatiere(id)); }

    public List<EnseignantReponse> listerEnseignants() { return enseignants.findAll().stream().map(this::versReponse).toList(); }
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
        if (patch.has("prenom")) enseignant.setPrenom(texte(patch, "prenom"));
        if (patch.has("nom")) enseignant.setNom(texte(patch, "nom"));
        if (patch.has("adresseMail")) enseignant.setAdresseMail(texte(patch, "adresseMail"));
        if (patch.has("matieres")) enseignant.setMatieres(resoudreMatieres(listeIdentifiants(patch, "matieres")));
        return versReponse(enseignants.save(enseignant));
    }
    public void supprimerEnseignant(int id) { enseignants.delete(trouverEnseignant(id)); }

    public List<NoteReponse> listerNotes() { return notes.findAll().stream().map(this::versReponse).toList(); }
    public NoteReponse obtenirNote(int id) { return versReponse(trouverNote(id)); }
    public NoteReponse creerNote(NoteRequete requete) {
        Note note = new Note(requete.note(), trouverEtudiant(requete.etudiantId()), trouverMatiere(requete.matiereId()), trouverEnseignant(requete.enseignantId()));
        return versReponse(notes.save(note));
    }
    public NoteReponse remplacerNote(int id, NoteRequete requete) {
        Note note = trouverNote(id);
        note.setNote(requete.note()); note.setEtudiant(trouverEtudiant(requete.etudiantId()));
        note.setMatiere(trouverMatiere(requete.matiereId())); note.setEnseignant(trouverEnseignant(requete.enseignantId()));
        return versReponse(notes.save(note));
    }
    public NoteReponse modifierPartiellementNote(int id, JsonNode patch) {
        Note note = trouverNote(id);
        if (patch.has("note")) {
            try { note.setNote(new BigDecimal(patch.get("note").asText())); }
            catch (Exception e) { throw new IllegalArgumentException("note doit être un nombre"); }
            if (note.getNote().compareTo(BigDecimal.ZERO) < 0 || note.getNote().compareTo(BigDecimal.valueOf(20)) > 0)
                throw new IllegalArgumentException("note doit être comprise entre 0 et 20");
        }
        if (patch.has("etudiantId")) note.setEtudiant(trouverEtudiant(identifiantPositif(patch, "etudiantId")));
        if (patch.has("matiereId")) note.setMatiere(trouverMatiere(identifiantPositif(patch, "matiereId")));
        if (patch.has("enseignantId")) note.setEnseignant(trouverEnseignant(identifiantPositif(patch, "enseignantId")));
        return versReponse(notes.save(note));
    }
    public void supprimerNote(int id) { notes.delete(trouverNote(id)); }

    private Etudiant trouverEtudiant(Integer id) { return etudiants.findById(id).orElseThrow(() -> introuvable("étudiant", id)); }
    private Matiere trouverMatiere(Integer id) { return matieres.findById(id).orElseThrow(() -> introuvable("matière", id)); }
    private Enseignant trouverEnseignant(Integer id) { return enseignants.findById(id).orElseThrow(() -> introuvable("enseignant", id)); }
    private Note trouverNote(Integer id) { return notes.findById(id).orElseThrow(() -> introuvable("note", id)); }
    private Set<Matiere> resoudreMatieres(List<Integer> identifiants) {
        Set<Matiere> resultat = new LinkedHashSet<>();
        if (identifiants != null) for (Integer id : identifiants) resultat.add(trouverMatiere(id));
        return resultat;
    }
    private List<Integer> listeIdentifiants(JsonNode objet, String champ) {
        JsonNode valeurs = objet.get(champ);
        if (!valeurs.isArray()) throw new IllegalArgumentException(champ + " doit être un tableau d’identifiants");
        List<Integer> resultat = new ArrayList<>();
        valeurs.forEach(valeur -> {
            if (!valeur.canConvertToInt() || valeur.asInt() < 1) throw new IllegalArgumentException("Chaque identifiant de matière doit être un entier positif");
            resultat.add(valeur.asInt());
        });
        return resultat;
    }
    private EtudiantReponse versReponse(Etudiant e) { return new EtudiantReponse(e.getId(), e.getPrenom(), e.getNom()); }
    private MatiereReponse versReponse(Matiere m) { return new MatiereReponse(m.getId(), m.getCode(), m.getNom(), m.getCoefficient()); }
    private EnseignantReponse versReponse(Enseignant e) {
        return new EnseignantReponse(e.getId(), e.getPrenom(), e.getNom(), e.getAdresseMail(), e.getMatieres().stream().map(this::versReponse).toList());
    }
    private NoteReponse versReponse(Note n) {
        return new NoteReponse(n.getId(), n.getNote(), n.getDateEnregistrement(), versReponse(n.getEtudiant()), versReponse(n.getMatiere()), versReponse(n.getEnseignant()));
    }
    private RuntimeException introuvable(String type, Integer id) { return new NoSuchElementException("Aucun(e) " + type + " avec l’identifiant " + id); }
    private String texte(JsonNode objet, String champ) {
        JsonNode valeur = objet.get(champ);
        if (valeur == null || !valeur.isTextual() || valeur.asText().isBlank()) throw new IllegalArgumentException(champ + " ne doit pas être vide");
        return valeur.asText().trim();
    }
    private int entierPositif(JsonNode objet, String champ) {
        JsonNode valeur = objet.get(champ);
        if (valeur == null || !valeur.canConvertToInt() || valeur.asInt() < 1) throw new IllegalArgumentException(champ + " doit être un entier positif");
        return valeur.asInt();
    }
    private int identifiantPositif(JsonNode objet, String champ) { return entierPositif(objet, champ); }
}

package com.ecampus.api.service;

import com.ecampus.api.dto.ObjetsApi.*;
import com.ecampus.api.entity.*;
import com.ecampus.api.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CommunicationService {
    private final AnnonceRepository annonces;
    private final NotificationRepository notifications;
    private final CompteRepository comptes;
    private final EtablissementRepository etablissements;

    public CommunicationService(AnnonceRepository annonces, NotificationRepository notifications,
                                CompteRepository comptes, EtablissementRepository etablissements) {
        this.annonces = annonces;
        this.notifications = notifications;
        this.comptes = comptes;
        this.etablissements = etablissements;
    }

    @Transactional(readOnly = true)
    public List<AnnonceReponse> annoncesPubliques() {
        return annonces.findByPublieeTrueOrderByDatePublicationDesc()
            .stream().map(this::versReponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AnnonceReponse> toutesAnnonces() {
        return annonces.findAllByOrderByDatePublicationDesc().stream().map(this::versReponse).toList();
    }

    public AnnonceReponse creerAnnonce(AnnonceRequete requete) {
        Annonce annonce = annonces.save(new Annonce(requete.titre().trim(),
            requete.contenu().trim(), requete.publiee()));
        if (annonce.isPubliee()) notifierEtudiants(annonce);
        return versReponse(annonce);
    }

    public AnnonceReponse modifierAnnonce(int id, AnnonceRequete requete) {
        Annonce annonce = annonces.findById(id)
            .orElseThrow(() -> new java.util.NoSuchElementException("Announcement not found"));
        boolean nouvelAvis = !annonce.isPubliee() && requete.publiee();
        annonce.modifier(requete.titre().trim(), requete.contenu().trim(), requete.publiee());
        annonces.save(annonce);
        if (nouvelAvis) notifierEtudiants(annonce);
        return versReponse(annonce);
    }

    public void supprimerAnnonce(int id) {
        Annonce annonce = annonces.findById(id)
            .orElseThrow(() -> new java.util.NoSuchElementException("Announcement not found"));
        annonces.delete(annonce);
    }

    @Transactional(readOnly = true)
    public List<NotificationReponse> notifications(int etudiantId) {
        return notifications.findByEtudiantIdOrderByDateCreationDesc(etudiantId)
            .stream().map(this::versReponse).toList();
    }

    public NotificationReponse marquerNotificationLue(int etudiantId, int notificationId) {
        Notification notification = notifications.findById(notificationId)
            .orElseThrow(() -> new java.util.NoSuchElementException("Notification not found"));
        if (!notification.getEtudiant().getId().equals(etudiantId)) {
            throw new java.util.NoSuchElementException("Notification not found");
        }
        notification.marquerLue();
        return versReponse(notifications.save(notification));
    }

    @Transactional(readOnly = true)
    public EtablissementReponse informationsEtablissement() {
        Etablissement e = etablissements.findById(1)
            .orElseThrow(() -> new java.util.NoSuchElementException("Institution information is not configured"));
        return versReponse(e);
    }

    public EtablissementReponse modifierEtablissement(EtablissementRequete requete) {
        Etablissement e = etablissements.findById(1).orElseGet(() ->
            new Etablissement(requete.nom().trim(), requete.adresse(), requete.adresseMail(),
                requete.telephone(), requete.siteWeb()));
        e.modifier(requete.nom().trim(), requete.adresse(), requete.adresseMail(),
            requete.telephone(), requete.siteWeb());
        return versReponse(etablissements.save(e));
    }

    private void notifierEtudiants(Annonce annonce) {
        List<Notification> aCreer = comptes.findByRole(Compte.Role.ETUDIANT).stream()
            .filter(compte -> compte.getEtudiant() != null)
            .map(compte -> new Notification(annonce.getTitre(), annonce.getContenu(), compte.getEtudiant()))
            .toList();
        notifications.saveAll(aCreer);
    }

    private AnnonceReponse versReponse(Annonce a) {
        return new AnnonceReponse(a.getId(), a.getTitre(), a.getContenu(), a.getDatePublication(), a.isPubliee());
    }
    private NotificationReponse versReponse(Notification n) {
        return new NotificationReponse(n.getId(), n.getTitre(), n.getContenu(), n.getDateCreation(), n.isLue());
    }
    private EtablissementReponse versReponse(Etablissement e) {
        return new EtablissementReponse(e.getNom(), e.getAdresse(), e.getAdresseMail(),
            e.getTelephone(), e.getSiteWeb());
    }
}

package com.ecampus.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ecampus.api.dto.ObjetsApi.AnnonceRequete;
import com.ecampus.api.entity.Annonce;
import com.ecampus.api.entity.Compte;
import com.ecampus.api.entity.Etudiant;
import com.ecampus.api.entity.Notification;
import com.ecampus.api.repository.AnnonceRepository;
import com.ecampus.api.repository.CompteRepository;
import com.ecampus.api.repository.EtablissementRepository;
import com.ecampus.api.repository.NotificationRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CommunicationServiceTest {
    @Test
    void publieUneAnnonceLongueSansTronquerLaNotification() {
        AnnonceRepository annonces = mock(AnnonceRepository.class);
        NotificationRepository notifications = mock(NotificationRepository.class);
        CompteRepository comptes = mock(CompteRepository.class);
        var service = new CommunicationService(
            annonces, notifications, comptes, mock(EtablissementRepository.class));
        String contenu = "a".repeat(5000);
        Etudiant etudiant = new Etudiant("Amina", "Mba");
        Compte compte = new Compte("amina", "hash", Compte.Role.ETUDIANT, etudiant, null);

        when(annonces.save(any(Annonce.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(comptes.findByRole(Compte.Role.ETUDIANT)).thenReturn(List.of(compte));

        service.creerAnnonce(new AnnonceRequete("Information", contenu, true));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Iterable<Notification>> capture =
            (ArgumentCaptor<Iterable<Notification>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Iterable.class);
        verify(notifications).saveAll(capture.capture());
        assertEquals(contenu, capture.getValue().iterator().next().getContenu());
    }
}

package com.fixit.backend.service;

import com.fixit.backend.entity.Notification;
import com.fixit.backend.entity.Utilisateur;
import com.fixit.backend.repository.NotificationRepository;
import com.fixit.backend.repository.UtilisateurRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UtilisateurRepository utilisateurRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UtilisateurRepository utilisateurRepository) {

        this.notificationRepository = notificationRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Create a notification
    public Notification creerNotification(
            Long idUtilisateur, String message) {

        Utilisateur utilisateur = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable."));

        Notification notification = new Notification();
        notification.setUtilisateur(utilisateur);
        notification.setMessage(message);

        return notificationRepository.save(notification);
    }

    // Retrieve notifications for a user
    public List<Notification> obtenirNotifications(Long idUtilisateur) {

        if (!utilisateurRepository.existsById(idUtilisateur)) {
            throw new RuntimeException("Utilisateur introuvable.");
        }

        return notificationRepository
                .findByUtilisateur_IdUtilisateurOrderByDateCreationDesc(
                        idUtilisateur);
    }

    // Mark a notification as read
    public Notification marquerCommeLue(
            Long idNotification, Long idUtilisateur) {

        Notification notification = notificationRepository
                .findById(idNotification)
                .orElseThrow(() ->
                        new RuntimeException("Notification introuvable."));

        verifierProprietaire(notification, idUtilisateur);

        notification.setEstLue(true);

        return notificationRepository.save(notification);
    }

    // Delete a notification
    public void supprimerNotification(
            Long idNotification, Long idUtilisateur) {

        Notification notification = notificationRepository
                .findById(idNotification)
                .orElseThrow(() ->
                        new RuntimeException("Notification introuvable."));

        verifierProprietaire(notification, idUtilisateur);

        notificationRepository.delete(notification);
    }

    // Verify that the notification belongs to the user
    private void verifierProprietaire(
            Notification notification, Long idUtilisateur) {

        if (!notification.getUtilisateur()
                .getIdUtilisateur().equals(idUtilisateur)) {

            throw new RuntimeException(
                    "Cette notification ne vous appartient pas.");
        }
    }
}

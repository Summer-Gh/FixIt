package com.fixit.backend.controller;

import com.fixit.backend.dto.NotificationResponse;
import com.fixit.backend.entity.Notification;
import com.fixit.backend.service.NotificationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    // Convert entity to response DTO
    private NotificationResponse convertir(Notification notification) {

        return new NotificationResponse(
                notification.getIdNotification(),
                notification.getMessage(),
                notification.getDateCreation(),
                notification.isEstLue(),
                notification.getUtilisateur().getIdUtilisateur()
        );
    }

    // Get all notifications for a user
    @GetMapping("/utilisateur/{idUtilisateur}")
    public ResponseEntity<?> obtenirNotifications(
            @PathVariable Long idUtilisateur) {

        try {
            List<NotificationResponse> notifications =
                    notificationService
                            .obtenirNotifications(idUtilisateur)
                            .stream()
                            .map(this::convertir)
                            .collect(Collectors.toList());

            return ResponseEntity.ok(notifications);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Mark a notification as read
    @PutMapping("/utilisateur/{idUtilisateur}/{idNotification}/lue")
    public ResponseEntity<?> marquerCommeLue(
            @PathVariable Long idUtilisateur,
            @PathVariable Long idNotification) {

        try {
            Notification notification =
                    notificationService.marquerCommeLue(
                            idNotification, idUtilisateur);

            return ResponseEntity.ok(convertir(notification));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Delete a notification
    @DeleteMapping("/utilisateur/{idUtilisateur}/{idNotification}")
    public ResponseEntity<?> supprimerNotification(
            @PathVariable Long idUtilisateur,
            @PathVariable Long idNotification) {

        try {
            notificationService.supprimerNotification(
                    idNotification, idUtilisateur);

            return ResponseEntity.ok(
                    "Notification supprimée avec succès.");

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
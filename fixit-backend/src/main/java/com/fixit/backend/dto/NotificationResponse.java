package com.fixit.backend.dto;

import java.time.LocalDateTime;

public class NotificationResponse {

    private Long idNotification;
    private String message;
    private LocalDateTime dateCreation;
    private boolean estLue;
    private Long idUtilisateur;

    public NotificationResponse(
            Long idNotification,
            String message,
            LocalDateTime dateCreation,
            boolean estLue,
            Long idUtilisateur) {

        this.idNotification = idNotification;
        this.message = message;
        this.dateCreation = dateCreation;
        this.estLue = estLue;
        this.idUtilisateur = idUtilisateur;
    }

    public Long getIdNotification() {
        return idNotification;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public boolean isEstLue() {
        return estLue;
    }

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }
}
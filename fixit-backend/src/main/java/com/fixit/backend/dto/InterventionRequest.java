package com.fixit.backend.dto;

import java.time.LocalDate;

public class InterventionRequest {

    private Long idSignalement;
    private Long idAdministrateur;
    private Long idAgent;
    private LocalDate datePrevisionnelle;
    private String commentaire;

    public InterventionRequest() {
    }

    public Long getIdSignalement() {
        return idSignalement;
    }

    public void setIdSignalement(Long idSignalement) {
        this.idSignalement = idSignalement;
    }

    public Long getIdAdministrateur() {
        return idAdministrateur;
    }

    public void setIdAdministrateur(Long idAdministrateur) {
        this.idAdministrateur = idAdministrateur;
    }

    public Long getIdAgent() {
        return idAgent;
    }

    public void setIdAgent(Long idAgent) {
        this.idAgent = idAgent;
    }

    public LocalDate getDatePrevisionnelle() {
        return datePrevisionnelle;
    }

    public void setDatePrevisionnelle(LocalDate datePrevisionnelle) {
        this.datePrevisionnelle = datePrevisionnelle;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
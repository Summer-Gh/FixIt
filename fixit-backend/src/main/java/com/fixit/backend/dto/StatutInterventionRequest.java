package com.fixit.backend.dto;

import com.fixit.backend.enums.StatutIntervention;

public class StatutInterventionRequest {

    private StatutIntervention statut;
    private String commentaire;

    public StatutInterventionRequest() {
    }

    public StatutIntervention getStatut() {
        return statut;
    }

    public void setStatut(StatutIntervention statut) {
        this.statut = statut;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
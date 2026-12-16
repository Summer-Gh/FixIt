package com.fixit.backend.dto;

public class DecisionSignalementRequest {

    private String decision;
    private String commentaire;

    public DecisionSignalementRequest() {
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
package com.fixit.backend.dto;

import com.fixit.backend.enums.StatutIntervention;
import java.time.LocalDate;

public class InterventionResponse {

    private Long idIntervention;
    private Long idSignalement;
    private Long idAdministrateur;
    private Long idAgent;
    private LocalDate datePrevisionnelle;
    private StatutIntervention statut;
    private String commentaire;

    public InterventionResponse(
            Long idIntervention,
            Long idSignalement,
            Long idAdministrateur,
            Long idAgent,
            LocalDate datePrevisionnelle,
            StatutIntervention statut,
            String commentaire) {

        this.idIntervention = idIntervention;
        this.idSignalement = idSignalement;
        this.idAdministrateur = idAdministrateur;
        this.idAgent = idAgent;
        this.datePrevisionnelle = datePrevisionnelle;
        this.statut = statut;
        this.commentaire = commentaire;
    }

    public Long getIdIntervention() {
        return idIntervention;
    }

    public Long getIdSignalement() {
        return idSignalement;
    }

    public Long getIdAdministrateur() {
        return idAdministrateur;
    }

    public Long getIdAgent() {
        return idAgent;
    }

    public LocalDate getDatePrevisionnelle() {
        return datePrevisionnelle;
    }

    public StatutIntervention getStatut() {
        return statut;
    }

    public String getCommentaire() {
        return commentaire;
    }
}
package com.fixit.backend.entity;

import com.fixit.backend.enums.StatutIntervention;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "interventions")
public class Intervention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idIntervention;

    private LocalDate datePrevisionnelle;

    @Enumerated(EnumType.STRING)
    private StatutIntervention statut = StatutIntervention.EN_ATTENTE;

    private String commentaire;

    @OneToOne
    @JoinColumn(name = "signalement_id", nullable = false, unique = true)
    private Signalement signalement;

    @ManyToOne
    @JoinColumn(name = "administrateur_id", nullable = false)
    private Administrateur administrateur;

    @ManyToOne
    @JoinColumn(name = "agent_id")
    private Agent agent;

    public Intervention() {
    }

    public Long getIdIntervention() {
        return idIntervention;
    }

    public void setIdIntervention(Long idIntervention) {
        this.idIntervention = idIntervention;
    }

    public LocalDate getDatePrevisionnelle() {
        return datePrevisionnelle;
    }

    public void setDatePrevisionnelle(LocalDate datePrevisionnelle) {
        this.datePrevisionnelle = datePrevisionnelle;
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

    public Signalement getSignalement() {
        return signalement;
    }

    public void setSignalement(Signalement signalement) {
        this.signalement = signalement;
    }

    public Administrateur getAdministrateur() {
        return administrateur;
    }

    public void setAdministrateur(Administrateur administrateur) {
        this.administrateur = administrateur;
    }

    public Agent getAgent() {
        return agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }
}
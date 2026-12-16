package com.fixit.backend.entity;

import com.fixit.backend.enums.StatutSignalement;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "historiques_suivi")
public class HistoriqueSuivi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHistorique;

    @Enumerated(EnumType.STRING)
    private StatutSignalement ancienStatut;

    @Enumerated(EnumType.STRING)
    private StatutSignalement nouveauStatut;

    @Column(name = "date_mise_a_jour")
    private LocalDateTime dateMiseAJour;

    private String commentaire;

    @ManyToOne
    @JoinColumn(name = "signalement_id", nullable = false)
    private Signalement signalement;

    public HistoriqueSuivi() {
        this.dateMiseAJour = LocalDateTime.now();
    }

    public Long getIdHistorique() {
        return idHistorique;
    }

    public void setIdHistorique(Long idHistorique) {
        this.idHistorique = idHistorique;
    }

    public StatutSignalement getAncienStatut() {
        return ancienStatut;
    }

    public void setAncienStatut(StatutSignalement ancienStatut) {
        this.ancienStatut = ancienStatut;
    }

    public StatutSignalement getNouveauStatut() {
        return nouveauStatut;
    }

    public void setNouveauStatut(StatutSignalement nouveauStatut) {
        this.nouveauStatut = nouveauStatut;
    }

    public LocalDateTime getDateMiseAJour() {
        return dateMiseAJour;
    }

    public void setDateMiseAJour(LocalDateTime dateMiseAJour) {
        this.dateMiseAJour = dateMiseAJour;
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
}
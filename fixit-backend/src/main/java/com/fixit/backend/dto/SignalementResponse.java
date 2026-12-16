package com.fixit.backend.dto;

import com.fixit.backend.enums.StatutSignalement;
import com.fixit.backend.enums.ValidationResolution;

import java.time.LocalDateTime;

public class SignalementResponse {

    private Long idSignalement;
    private String titre;
    private String description;
    private LocalDateTime dateCreation;
    private String photo;
    private String localisation;
    private StatutSignalement statut;
    private Long idCitoyen;
    private Long idCategorie;
    private String categorie;
    private ValidationResolution validationResolution;

    public SignalementResponse(
            Long idSignalement,
            String titre,
            String description,
            LocalDateTime dateCreation,
            String photo,
            String localisation,
            StatutSignalement statut,
            Long idCitoyen,
            Long idCategorie,
            String categorie,
            ValidationResolution validationResolution) {

        this.idSignalement = idSignalement;
        this.titre = titre;
        this.description = description;
        this.dateCreation = dateCreation;
        this.photo = photo;
        this.localisation = localisation;
        this.statut = statut;
        this.idCitoyen = idCitoyen;
        this.idCategorie = idCategorie;
        this.categorie = categorie;
        this.validationResolution = validationResolution;
    }

    public Long getIdSignalement() {
        return idSignalement;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public String getPhoto() {
        return photo;
    }

    public String getLocalisation() {
        return localisation;
    }

    public StatutSignalement getStatut() {
        return statut;
    }

    public Long getIdCitoyen() {
        return idCitoyen;
    }

    public Long getIdCategorie() {
        return idCategorie;
    }

    public String getCategorie() {
        return categorie;
    }

    public ValidationResolution getValidationResolution() {
        return validationResolution;
    }
}
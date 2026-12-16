package com.fixit.backend.dto;

public class SignalementRequest {

    private String titre;
    private String description;
    private String photo;
    private String localisation;
    private Long idCitoyen;
    private Long idCategorie;

    public SignalementRequest() {
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getLocalisation() {
        return localisation;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    public Long getIdCitoyen() {
        return idCitoyen;
    }

    public void setIdCitoyen(Long idCitoyen) {
        this.idCitoyen = idCitoyen;
    }

    public Long getIdCategorie() {
        return idCategorie;
    }

    public void setIdCategorie(Long idCategorie) {
        this.idCategorie = idCategorie;
    }
}
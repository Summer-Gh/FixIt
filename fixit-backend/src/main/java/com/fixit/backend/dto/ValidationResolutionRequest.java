package com.fixit.backend.dto;

import com.fixit.backend.enums.ValidationResolution;

public class ValidationResolutionRequest {

    private Long idCitoyen;
    private ValidationResolution validationResolution;

    public ValidationResolutionRequest() {
    }

    public Long getIdCitoyen() {
        return idCitoyen;
    }

    public void setIdCitoyen(Long idCitoyen) {
        this.idCitoyen = idCitoyen;
    }

    public ValidationResolution getValidationResolution() {
        return validationResolution;
    }

    public void setValidationResolution(
            ValidationResolution validationResolution) {
        this.validationResolution = validationResolution;
    }
}
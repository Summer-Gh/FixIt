package com.fixit.backend.controller;

import com.fixit.backend.dto.ValidationResolutionRequest;
import com.fixit.backend.entity.Signalement;
import com.fixit.backend.service.ResolutionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/signalements")
public class ResolutionController {

    private final ResolutionService resolutionService;

    public ResolutionController(ResolutionService resolutionService) {
        this.resolutionService = resolutionService;
    }

    @PutMapping("/{id}/validation-resolution")
    public ResponseEntity<?> validerResolution(
            @PathVariable Long id,
            @RequestBody ValidationResolutionRequest request) {

        try {
            Signalement signalement =
                    resolutionService.validerResolution(id, request);

            return ResponseEntity.ok(Map.of(
                    "message", "Votre réponse a été enregistrée.",
                    "idSignalement", signalement.getIdSignalement(),
                    "statut", signalement.getStatut(),
                    "validationResolution",
                    signalement.getValidationResolution()
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }
}
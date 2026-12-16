package com.fixit.backend.controller;

import com.fixit.backend.dto.DecisionSignalementRequest;
import com.fixit.backend.entity.Signalement;
import com.fixit.backend.service.DecisionSignalementService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/signalements")
public class DecisionSignalementController {

    private final DecisionSignalementService decisionService;

    public DecisionSignalementController(
            DecisionSignalementService decisionService) {
        this.decisionService = decisionService;
    }

    @PutMapping("/{id}/decision")
    public ResponseEntity<?> traiterDecision(
            @PathVariable Long id,
            @RequestBody DecisionSignalementRequest request) {

        try {
            Signalement signalement =
                    decisionService.traiterDecision(id, request);

            return ResponseEntity.ok(Map.of(
                    "message", "Décision enregistrée avec succès.",
                    "idSignalement", signalement.getIdSignalement(),
                    "nouveauStatut", signalement.getStatut().name()
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
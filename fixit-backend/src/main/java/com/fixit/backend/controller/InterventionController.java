package com.fixit.backend.controller;

import com.fixit.backend.dto.InterventionRequest;
import com.fixit.backend.dto.InterventionResponse;
import com.fixit.backend.dto.StatutInterventionRequest;
import com.fixit.backend.entity.Intervention;
import com.fixit.backend.service.InterventionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/interventions")
public class InterventionController {

    private final InterventionService interventionService;

    public InterventionController(
            InterventionService interventionService) {
        this.interventionService = interventionService;
    }

    private InterventionResponse convertir(Intervention intervention) {
        return new InterventionResponse(
                intervention.getIdIntervention(),
                intervention.getSignalement().getIdSignalement(),
                intervention.getAdministrateur().getIdUtilisateur(),
                intervention.getAgent().getIdUtilisateur(),
                intervention.getDatePrevisionnelle(),
                intervention.getStatut(),
                intervention.getCommentaire()
        );
    }

    // Create an intervention
    @PostMapping
    public ResponseEntity<?> creer(
            @RequestBody InterventionRequest request) {
        try {
            Intervention intervention =
                    interventionService.creer(request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertir(intervention));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all interventions
    @GetMapping
    public ResponseEntity<List<InterventionResponse>> obtenirToutes() {

        List<InterventionResponse> interventions =
                interventionService.obtenirToutes()
                        .stream()
                        .map(this::convertir)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(interventions);
    }

    // Get intervention by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenirParId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                    convertir(interventionService.obtenirParId(id)));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // Get interventions assigned to an agent
    @GetMapping("/agent/{idAgent}")
    public ResponseEntity<List<InterventionResponse>> obtenirParAgent(
            @PathVariable Long idAgent) {

        List<InterventionResponse> interventions =
                interventionService.obtenirParAgent(idAgent)
                        .stream()
                        .map(this::convertir)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(interventions);
    }

    // Agent updates intervention status
    @PutMapping("/{id}/statut")
    public ResponseEntity<?> mettreAJourStatut(
            @PathVariable Long id,
            @RequestBody StatutInterventionRequest request) {

        try {
            Intervention intervention =
                    interventionService.mettreAJourStatut(id, request);

            return ResponseEntity.ok(convertir(intervention));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
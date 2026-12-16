package com.fixit.backend.controller;

import com.fixit.backend.dto.InscriptionRequest;
import com.fixit.backend.dto.ConnexionRequest;
import com.fixit.backend.entity.Citoyen;
import com.fixit.backend.entity.Agent;
import com.fixit.backend.entity.Administrateur;
import com.fixit.backend.entity.Utilisateur;
import com.fixit.backend.service.CitoyenService;
import com.fixit.backend.service.AuthentificationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class UtilisateurController {

    private final CitoyenService citoyenService;
    private final AuthentificationService authentificationService;

    public UtilisateurController(
            CitoyenService citoyenService,
            AuthentificationService authentificationService) {
        this.citoyenService = citoyenService;
        this.authentificationService = authentificationService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> inscrire(
            @RequestBody InscriptionRequest request) {
        try {
            Citoyen citoyen = citoyenService.inscrire(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                    "message", "Inscription réussie",
                    "id", citoyen.getIdUtilisateur(),
                    "nom", citoyen.getNom(),
                    "email", citoyen.getEmail()
                )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> connecter(
            @RequestBody ConnexionRequest request) {
        try {
            Utilisateur utilisateur = authentificationService.connecter(
                    request.getEmail(),
                    request.getMotDePasse()
            );

            String role;

            if (utilisateur instanceof Agent) {
                role = "AGENT";
            } else if (utilisateur instanceof Administrateur) {
                role = "ADMINISTRATEUR";
            } else {
                role = "CITOYEN";
            }

            return ResponseEntity.ok(
                Map.of(
                    "message", "Connexion réussie",
                    "id", utilisateur.getIdUtilisateur(),
                    "nom", utilisateur.getNom(),
                    "email", utilisateur.getEmail(),
                    "role", role
                )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
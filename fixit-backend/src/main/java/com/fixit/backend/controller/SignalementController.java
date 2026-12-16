package com.fixit.backend.controller;

import com.fixit.backend.dto.SignalementRequest;
import com.fixit.backend.dto.SignalementResponse;
import com.fixit.backend.entity.Signalement;
import com.fixit.backend.service.SignalementService;
import com.fixit.backend.enums.StatutSignalement;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/signalements")
public class SignalementController {

    private final SignalementService signalementService;

    public SignalementController(SignalementService signalementService) {
        this.signalementService = signalementService;
    }

    private SignalementResponse convertir(Signalement s) {
        return new SignalementResponse(
                s.getIdSignalement(),
                s.getTitre(),
                s.getDescription(),
                s.getDateCreation(),
                s.getPhoto(),
                s.getLocalisation(),
                s.getStatut(),
                s.getCitoyen().getIdUtilisateur(),
                s.getCategorie().getIdCategorie(),
                s.getCategorie().getLibelle(),
                s.getValidationResolution()
        );
    }

    // UPLOAD PHOTO
    @PostMapping(value = "/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadPhoto(
            @RequestParam("photo") MultipartFile photo) {

        try {
            if (photo == null || photo.isEmpty()) {
                return ResponseEntity.badRequest().body("Aucune photo reçue.");
            }

            String contentType = photo.getContentType();

            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest()
                        .body("Le fichier doit être une image.");
            }

            Path dossier = Path.of("uploads").toAbsolutePath().normalize();
            Files.createDirectories(dossier);

            String extension = ".jpg";

            if ("image/png".equalsIgnoreCase(contentType)) {
                extension = ".png";
            } else if ("image/webp".equalsIgnoreCase(contentType)) {
                extension = ".webp";
            }

            String nomFichier = UUID.randomUUID() + extension;

            Path destination = dossier.resolve(nomFichier).normalize();

            if (!destination.startsWith(dossier)) {
                return ResponseEntity.badRequest()
                        .body("Nom de fichier invalide.");
            }

            Files.copy(photo.getInputStream(), destination);

            return ResponseEntity.ok(
                    Map.of("photo", "/uploads/" + nomFichier)
            );

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de l'enregistrement de la photo.");
        }
    }

    // CREATE
    @PostMapping
    public ResponseEntity<?> creer(@RequestBody SignalementRequest request) {
        try {
            Signalement signalement = signalementService.creer(request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertir(signalement));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // READ ALL
    @GetMapping
    public List<SignalementResponse> obtenirTous() {
        return signalementService.obtenirTous()
                .stream()
                .map(this::convertir)
                .toList();
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenirParId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                    convertir(signalementService.obtenirParId(id))
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // READ BY CITIZEN
    @GetMapping("/citoyen/{id}")
    public List<SignalementResponse> obtenirParCitoyen(@PathVariable Long id) {
        return signalementService.obtenirParCitoyen(id)
                .stream()
                .map(this::convertir)
                .toList();
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<?> modifier(
            @PathVariable Long id,
            @RequestBody SignalementRequest request) {

        try {
            Signalement signalement = signalementService.modifier(id, request);
            return ResponseEntity.ok(convertir(signalement));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable Long id) {
        try {
            signalementService.supprimer(id);
            return ResponseEntity.noContent().build();

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // FILTER BY STATUS
    @GetMapping("/statut/{statut}")
    public ResponseEntity<?> obtenirParStatut(@PathVariable String statut) {
        try {
            StatutSignalement statutEnum =
                    StatutSignalement.valueOf(statut.toUpperCase());

            List<SignalementResponse> resultats =
                    signalementService.obtenirParStatut(statutEnum)
                            .stream()
                            .map(this::convertir)
                            .toList();

            return ResponseEntity.ok(resultats);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Statut invalide.");
        }
    }
}
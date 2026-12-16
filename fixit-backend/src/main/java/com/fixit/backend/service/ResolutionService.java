package com.fixit.backend.service;

import com.fixit.backend.dto.ValidationResolutionRequest;
import com.fixit.backend.entity.Administrateur;
import com.fixit.backend.entity.Signalement;
import com.fixit.backend.enums.StatutSignalement;
import com.fixit.backend.enums.ValidationResolution;
import com.fixit.backend.repository.AdministrateurRepository;
import com.fixit.backend.repository.SignalementRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResolutionService {

    private final SignalementRepository signalementRepository;
    private final AdministrateurRepository administrateurRepository;
    private final NotificationService notificationService;

    public ResolutionService(
            SignalementRepository signalementRepository,
            AdministrateurRepository administrateurRepository,
            NotificationService notificationService) {

        this.signalementRepository = signalementRepository;
        this.administrateurRepository = administrateurRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public Signalement validerResolution(
            Long idSignalement,
            ValidationResolutionRequest request) {

        Signalement signalement = signalementRepository
                .findById(idSignalement)
                .orElseThrow(() ->
                        new RuntimeException("Signalement introuvable."));

        if (request.getIdCitoyen() == null) {
            throw new RuntimeException(
                    "L'identifiant du citoyen est obligatoire.");
        }

        if (request.getValidationResolution() == null) {
            throw new RuntimeException(
                    "La décision du citoyen est obligatoire.");
        }

        if (signalement.getStatut() != StatutSignalement.RESOLU) {
            throw new RuntimeException(
                    "Vous ne pouvez répondre que lorsqu'un signalement est résolu.");
        }

        if (!signalement.getCitoyen().getIdUtilisateur()
                .equals(request.getIdCitoyen())) {
            throw new RuntimeException(
                    "Vous ne pouvez pas répondre au signalement d'un autre citoyen.");
        }

        if (signalement.getValidationResolution()
                != ValidationResolution.EN_ATTENTE) {
            throw new RuntimeException(
                    "Vous avez déjà répondu à cette résolution.");
        }

        ValidationResolution decision =
                request.getValidationResolution();

        if (decision == ValidationResolution.EN_ATTENTE) {
            throw new RuntimeException(
                    "Veuillez confirmer ou contester la résolution.");
        }

        signalement.setValidationResolution(decision);

        Signalement signalementEnregistre =
                signalementRepository.save(signalement);

        // Notification envoyée à tous les administrateurs
        String message;

        if (decision == ValidationResolution.CONFIRMEE) {
            message = "Le citoyen a confirmé la résolution du signalement \""
                    + signalement.getTitre() + "\".";
        } else {
            message = "Le citoyen a contesté la résolution du signalement \""
                    + signalement.getTitre() + "\".";
        }

        for (Administrateur administrateur :
                administrateurRepository.findAll()) {

            notificationService.creerNotification(
                    administrateur.getIdUtilisateur(),
                    message
            );
        }

        return signalementEnregistre;
    }
}
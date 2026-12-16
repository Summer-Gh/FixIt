package com.fixit.backend.service;

import com.fixit.backend.dto.DecisionSignalementRequest;
import com.fixit.backend.entity.Signalement;
import com.fixit.backend.entity.HistoriqueSuivi;
import com.fixit.backend.enums.StatutSignalement;
import com.fixit.backend.repository.SignalementRepository;
import com.fixit.backend.repository.HistoriqueSuiviRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DecisionSignalementService {

    private final SignalementRepository signalementRepository;
    private final HistoriqueSuiviRepository historiqueRepository;
    private final NotificationService notificationService;

    public DecisionSignalementService(
            SignalementRepository signalementRepository,
            HistoriqueSuiviRepository historiqueRepository,
            NotificationService notificationService) {

        this.signalementRepository = signalementRepository;
        this.historiqueRepository = historiqueRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public Signalement traiterDecision(
            Long idSignalement,
            DecisionSignalementRequest request) {

        Signalement signalement = signalementRepository.findById(idSignalement)
                .orElseThrow(() ->
                        new RuntimeException("Signalement introuvable."));

        if (signalement.getStatut() != StatutSignalement.EN_ATTENTE) {
            throw new RuntimeException(
                    "Ce signalement a déjà été traité.");
        }

        StatutSignalement nouveauStatut;

        if ("ACCEPTE".equalsIgnoreCase(request.getDecision())) {
            nouveauStatut = StatutSignalement.ACCEPTE;

        } else if ("REJETE".equalsIgnoreCase(request.getDecision())) {
            nouveauStatut = StatutSignalement.REJETE;

        } else {
            throw new RuntimeException(
                    "Décision invalide. Utilisez ACCEPTE ou REJETE.");
        }

        StatutSignalement ancienStatut = signalement.getStatut();

        // Update report status
        signalement.setStatut(nouveauStatut);

        Signalement signalementEnregistre =
                signalementRepository.save(signalement);

        // Save tracking history
        HistoriqueSuivi historique = new HistoriqueSuivi();
        historique.setAncienStatut(ancienStatut);
        historique.setNouveauStatut(nouveauStatut);
        historique.setDateMiseAJour(LocalDateTime.now());
        historique.setCommentaire(request.getCommentaire());
        historique.setSignalement(signalement);

        historiqueRepository.save(historique);

        // Automatically notify the citizen
        Long idCitoyen = signalement.getCitoyen().getIdUtilisateur();

        String message;

        if (nouveauStatut == StatutSignalement.ACCEPTE) {
            message = "Votre signalement \"" + signalement.getTitre()
                    + "\" a été accepté.";
        } else {
            message = "Votre signalement \"" + signalement.getTitre()
                    + "\" a été rejeté.";
        }

        notificationService.creerNotification(idCitoyen, message);

        return signalementEnregistre;
    }
}
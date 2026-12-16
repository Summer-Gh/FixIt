package com.fixit.backend.service;

import com.fixit.backend.dto.InterventionRequest;
import com.fixit.backend.dto.StatutInterventionRequest;
import com.fixit.backend.entity.*;
import com.fixit.backend.enums.StatutIntervention;
import com.fixit.backend.enums.StatutSignalement;
import com.fixit.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InterventionService {

    private final InterventionRepository interventionRepository;
    private final SignalementRepository signalementRepository;
    private final AdministrateurRepository administrateurRepository;
    private final AgentRepository agentRepository;
    private final HistoriqueSuiviRepository historiqueSuiviRepository;
    private final NotificationService notificationService;

    public InterventionService(
            InterventionRepository interventionRepository,
            SignalementRepository signalementRepository,
            AdministrateurRepository administrateurRepository,
            AgentRepository agentRepository,
            HistoriqueSuiviRepository historiqueSuiviRepository,
            NotificationService notificationService) {

        this.interventionRepository = interventionRepository;
        this.signalementRepository = signalementRepository;
        this.administrateurRepository = administrateurRepository;
        this.agentRepository = agentRepository;
        this.historiqueSuiviRepository = historiqueSuiviRepository;
        this.notificationService = notificationService;
    }

    // Create an intervention and notify the assigned agent
    @Transactional
    public Intervention creer(InterventionRequest request) {

        Signalement signalement = signalementRepository
                .findById(request.getIdSignalement())
                .orElseThrow(() ->
                        new RuntimeException("Signalement introuvable."));

        if (signalement.getStatut() != StatutSignalement.ACCEPTE) {
            throw new RuntimeException(
                    "Une intervention ne peut être créée que pour un signalement accepté.");
        }

        if (interventionRepository
                .findBySignalement_IdSignalement(request.getIdSignalement())
                .isPresent()) {
            throw new RuntimeException(
                    "Une intervention existe déjà pour ce signalement.");
        }

        Administrateur administrateur = administrateurRepository
                .findById(request.getIdAdministrateur())
                .orElseThrow(() ->
                        new RuntimeException("Administrateur introuvable."));

        Agent agent = agentRepository
                .findById(request.getIdAgent())
                .orElseThrow(() ->
                        new RuntimeException("Agent introuvable."));

        Intervention intervention = new Intervention();

        intervention.setSignalement(signalement);
        intervention.setAdministrateur(administrateur);
        intervention.setAgent(agent);
        intervention.setDatePrevisionnelle(
                request.getDatePrevisionnelle());
        intervention.setCommentaire(request.getCommentaire());
        intervention.setStatut(StatutIntervention.EN_ATTENTE);

        Intervention interventionEnregistree =
                interventionRepository.save(intervention);

        // Automatically notify the assigned agent
        String message = "Une nouvelle intervention vous a été attribuée "
                + "pour le signalement \""
                + signalement.getTitre() + "\".";

        notificationService.creerNotification(
                agent.getIdUtilisateur(), message);

        return interventionEnregistree;
    }

    // Get all interventions
    public List<Intervention> obtenirToutes() {
        return interventionRepository.findAll();
    }

    // Get one intervention
    public Intervention obtenirParId(Long id) {
        return interventionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Intervention introuvable."));
    }

    // Get interventions assigned to an agent
    public List<Intervention> obtenirParAgent(Long idAgent) {
        return interventionRepository.findByAgent_IdUtilisateur(idAgent);
    }

    // Update intervention status and associated report
    @Transactional
    public Intervention mettreAJourStatut(
            Long idIntervention,
            StatutInterventionRequest request) {

        Intervention intervention = obtenirParId(idIntervention);

        if (request.getStatut() == null) {
            throw new RuntimeException(
                    "Le nouveau statut est obligatoire.");
        }

        StatutIntervention nouveauStatut = request.getStatut();
        StatutIntervention ancienStatutIntervention =
                intervention.getStatut();

        if (nouveauStatut == ancienStatutIntervention) {
            throw new RuntimeException(
                    "L'intervention possède déjà ce statut.");
        }

        if (nouveauStatut == StatutIntervention.EN_ATTENTE) {
            throw new RuntimeException(
                    "L'agent ne peut pas remettre une intervention en attente.");
        }

        if (ancienStatutIntervention == StatutIntervention.TERMINEE) {
            throw new RuntimeException(
                    "Cette intervention est déjà terminée.");
        }

        if (nouveauStatut == StatutIntervention.TERMINEE
                && ancienStatutIntervention != StatutIntervention.EN_COURS) {
            throw new RuntimeException(
                    "L'intervention doit d'abord être en cours.");
        }

        Signalement signalement = intervention.getSignalement();

        StatutSignalement ancienStatutSignalement =
                signalement.getStatut();

        StatutSignalement nouveauStatutSignalement;

        if (nouveauStatut == StatutIntervention.EN_COURS) {
            nouveauStatutSignalement =
                    StatutSignalement.EN_COURS_DE_TRAITEMENT;
        } else {
            nouveauStatutSignalement = StatutSignalement.RESOLU;
        }

        // Update intervention
        intervention.setStatut(nouveauStatut);

        if (request.getCommentaire() != null
                && !request.getCommentaire().isBlank()) {
            intervention.setCommentaire(request.getCommentaire());
        }

        // Update report and create tracking history
        if (ancienStatutSignalement != nouveauStatutSignalement) {

            signalement.setStatut(nouveauStatutSignalement);
            signalementRepository.save(signalement);

            HistoriqueSuivi historique = new HistoriqueSuivi();
            historique.setAncienStatut(ancienStatutSignalement);
            historique.setNouveauStatut(nouveauStatutSignalement);
            historique.setDateMiseAJour(LocalDateTime.now());
            historique.setCommentaire(request.getCommentaire());
            historique.setSignalement(signalement);

            historiqueSuiviRepository.save(historique);
        }

        Intervention interventionEnregistree =
                interventionRepository.save(intervention);

        // Automatically notify the citizen
        Long idCitoyen =
                signalement.getCitoyen().getIdUtilisateur();

        String message;

        if (nouveauStatut == StatutIntervention.EN_COURS) {
            message = "Le traitement de votre signalement \""
                    + signalement.getTitre()
                    + "\" a commencé.";
        } else {
            message = "Votre signalement \""
                    + signalement.getTitre()
                    + "\" a été résolu.";
        }

        notificationService.creerNotification(idCitoyen, message);

        return interventionEnregistree;
    }
}
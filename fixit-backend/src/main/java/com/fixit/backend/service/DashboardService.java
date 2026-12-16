package com.fixit.backend.service;

import com.fixit.backend.dto.DashboardStatistiquesResponse;
import com.fixit.backend.enums.StatutSignalement;
import com.fixit.backend.enums.StatutIntervention;
import com.fixit.backend.enums.ValidationResolution;
import com.fixit.backend.repository.SignalementRepository;
import com.fixit.backend.repository.InterventionRepository;

import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final SignalementRepository signalementRepository;
    private final InterventionRepository interventionRepository;

    public DashboardService(
            SignalementRepository signalementRepository,
            InterventionRepository interventionRepository) {

        this.signalementRepository = signalementRepository;
        this.interventionRepository = interventionRepository;
    }

    public DashboardStatistiquesResponse obtenirStatistiques() {

        return new DashboardStatistiquesResponse(

                // Signalements
                signalementRepository.count(),

                signalementRepository.countByStatut(
                        StatutSignalement.EN_ATTENTE),

                signalementRepository.countByStatut(
                        StatutSignalement.ACCEPTE),

                signalementRepository.countByStatut(
                        StatutSignalement.EN_COURS_DE_TRAITEMENT),

                signalementRepository.countByStatut(
                        StatutSignalement.RESOLU),

                signalementRepository.countByStatut(
                        StatutSignalement.REJETE),

                // Interventions
                interventionRepository.count(),

                interventionRepository.countByStatut(
                        StatutIntervention.EN_ATTENTE),

                interventionRepository.countByStatut(
                        StatutIntervention.EN_COURS),

                interventionRepository.countByStatut(
                        StatutIntervention.TERMINEE),

                // Décisions des citoyens
                signalementRepository.countByValidationResolution(
                        ValidationResolution.CONFIRMEE),

                signalementRepository.countByValidationResolution(
                        ValidationResolution.CONTESTEE)
        );
    }
}
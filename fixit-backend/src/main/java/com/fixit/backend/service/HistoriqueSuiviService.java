package com.fixit.backend.service;

import com.fixit.backend.entity.HistoriqueSuivi;
import com.fixit.backend.entity.Signalement;
import com.fixit.backend.enums.StatutSignalement;
import com.fixit.backend.repository.HistoriqueSuiviRepository;
import com.fixit.backend.repository.SignalementRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HistoriqueSuiviService {

    private final HistoriqueSuiviRepository historiqueRepository;
    private final SignalementRepository signalementRepository;

    public HistoriqueSuiviService(
            HistoriqueSuiviRepository historiqueRepository,
            SignalementRepository signalementRepository) {

        this.historiqueRepository = historiqueRepository;
        this.signalementRepository = signalementRepository;
    }

    // Add a status change to the history
    public HistoriqueSuivi ajouterHistorique(
            Long idSignalement,
            StatutSignalement ancienStatut,
            StatutSignalement nouveauStatut,
            String commentaire) {

        Signalement signalement = signalementRepository.findById(idSignalement)
                .orElseThrow(() -> new RuntimeException("Signalement introuvable"));

        HistoriqueSuivi historique = new HistoriqueSuivi();

        historique.setSignalement(signalement);
        historique.setAncienStatut(ancienStatut);
        historique.setNouveauStatut(nouveauStatut);
        historique.setCommentaire(commentaire);

        return historiqueRepository.save(historique);
    }

    // Retrieve the history of a report
    public List<HistoriqueSuivi> obtenirHistorique(Long idSignalement) {
        return historiqueRepository
                .findBySignalement_IdSignalementOrderByDateMiseAJourDesc(idSignalement);
    }
}
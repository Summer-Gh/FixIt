package com.fixit.backend.service;

import com.fixit.backend.dto.SignalementRequest;
import com.fixit.backend.entity.Signalement;
import com.fixit.backend.entity.Citoyen;
import com.fixit.backend.entity.Categorie;
import com.fixit.backend.entity.Administrateur;
import com.fixit.backend.enums.StatutSignalement;

import com.fixit.backend.repository.SignalementRepository;
import com.fixit.backend.repository.CitoyenRepository;
import com.fixit.backend.repository.CategorieRepository;
import com.fixit.backend.repository.AdministrateurRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SignalementService {

    private final SignalementRepository signalementRepository;
    private final CitoyenRepository citoyenRepository;
    private final CategorieRepository categorieRepository;
    private final AdministrateurRepository administrateurRepository;
    private final NotificationService notificationService;

    public SignalementService(
            SignalementRepository signalementRepository,
            CitoyenRepository citoyenRepository,
            CategorieRepository categorieRepository,
            AdministrateurRepository administrateurRepository,
            NotificationService notificationService) {

        this.signalementRepository = signalementRepository;
        this.citoyenRepository = citoyenRepository;
        this.categorieRepository = categorieRepository;
        this.administrateurRepository = administrateurRepository;
        this.notificationService = notificationService;
    }

    // CREATE
    @Transactional
    public Signalement creer(SignalementRequest request) {

        Citoyen citoyen = citoyenRepository.findById(request.getIdCitoyen())
                .orElseThrow(() ->
                        new RuntimeException("Citoyen introuvable."));

        Categorie categorie = categorieRepository.findById(request.getIdCategorie())
                .orElseThrow(() ->
                        new RuntimeException("Catégorie introuvable."));

        Signalement signalement = new Signalement();

        signalement.setTitre(request.getTitre());
        signalement.setDescription(request.getDescription());
        signalement.setPhoto(request.getPhoto());
        signalement.setLocalisation(request.getLocalisation());
        signalement.setCitoyen(citoyen);
        signalement.setCategorie(categorie);
        signalement.setStatut(StatutSignalement.EN_ATTENTE);

        Signalement signalementEnregistre =
                signalementRepository.save(signalement);

        // Notify all administrators
        String message = "Un nouveau signalement a été soumis : \""
                + signalementEnregistre.getTitre()
                + "\". Il est en attente de traitement.";

        List<Administrateur> administrateurs =
                administrateurRepository.findAll();

        for (Administrateur administrateur : administrateurs) {
            notificationService.creerNotification(
                    administrateur.getIdUtilisateur(),
                    message
            );
        }

        return signalementEnregistre;
    }

    // READ ALL
    public List<Signalement> obtenirTous() {
        return signalementRepository.findAll();
    }

    // READ ONE
    public Signalement obtenirParId(Long id) {
        return signalementRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Signalement introuvable."));
    }

    // READ BY CITIZEN
    public List<Signalement> obtenirParCitoyen(Long idCitoyen) {
        return signalementRepository.findByCitoyen_IdUtilisateur(idCitoyen);
    }

    // UPDATE
    public Signalement modifier(Long id, SignalementRequest request) {

        Signalement signalement = obtenirParId(id);

        signalement.setTitre(request.getTitre());
        signalement.setDescription(request.getDescription());
        signalement.setPhoto(request.getPhoto());
        signalement.setLocalisation(request.getLocalisation());

        if (request.getIdCategorie() != null) {
            Categorie categorie = categorieRepository.findById(request.getIdCategorie())
                    .orElseThrow(() ->
                            new RuntimeException("Catégorie introuvable."));

            signalement.setCategorie(categorie);
        }

        return signalementRepository.save(signalement);
    }

    // DELETE
    public void supprimer(Long id) {
        Signalement signalement = obtenirParId(id);
        signalementRepository.delete(signalement);
    }

    // FILTER BY STATUS
    public List<Signalement> obtenirParStatut(StatutSignalement statut) {
        return signalementRepository.findByStatut(statut);
    }
}
package com.fixit.backend.repository;

import com.fixit.backend.entity.Signalement;
import com.fixit.backend.enums.StatutSignalement;
import com.fixit.backend.enums.ValidationResolution;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SignalementRepository
        extends JpaRepository<Signalement, Long> {

    List<Signalement> findByCitoyen_IdUtilisateur(Long idCitoyen);

    List<Signalement> findByStatut(StatutSignalement statut);

    long countByStatut(StatutSignalement statut);

    long countByValidationResolution(ValidationResolution validationResolution);
}
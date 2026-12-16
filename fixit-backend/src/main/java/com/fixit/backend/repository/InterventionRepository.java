package com.fixit.backend.repository;

import com.fixit.backend.entity.Intervention;
import com.fixit.backend.enums.StatutIntervention;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterventionRepository
        extends JpaRepository<Intervention, Long> {

    List<Intervention> findByAgent_IdUtilisateur(Long idAgent);

    Optional<Intervention> findBySignalement_IdSignalement(
            Long idSignalement);

    long countByStatut(StatutIntervention statut);
}
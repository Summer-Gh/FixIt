package com.fixit.backend.repository;

import com.fixit.backend.entity.HistoriqueSuivi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistoriqueSuiviRepository extends JpaRepository<HistoriqueSuivi, Long> {

    List<HistoriqueSuivi> findBySignalement_IdSignalementOrderByDateMiseAJourDesc(Long idSignalement);
}
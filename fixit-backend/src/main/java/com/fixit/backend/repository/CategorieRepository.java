package com.fixit.backend.repository;

import com.fixit.backend.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    Optional<Categorie> findByLibelleIgnoreCase(String libelle);
}
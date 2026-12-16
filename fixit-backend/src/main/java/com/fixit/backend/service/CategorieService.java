package com.fixit.backend.service;

import com.fixit.backend.entity.Categorie;
import com.fixit.backend.repository.CategorieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategorieService {

    private final CategorieRepository categorieRepository;

    public CategorieService(CategorieRepository categorieRepository) {
        this.categorieRepository = categorieRepository;
    }

    public List<Categorie> obtenirToutes() {
        return categorieRepository.findAll();
    }
}
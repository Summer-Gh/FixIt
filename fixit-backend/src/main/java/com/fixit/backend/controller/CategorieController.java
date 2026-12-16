package com.fixit.backend.controller;

import com.fixit.backend.entity.Categorie;
import com.fixit.backend.service.CategorieService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    private final CategorieService categorieService;

    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    @GetMapping
    public List<Categorie> obtenirToutes() {
        return categorieService.obtenirToutes();
    }
}
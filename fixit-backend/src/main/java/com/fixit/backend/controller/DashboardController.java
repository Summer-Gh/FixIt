package com.fixit.backend.controller;

import com.fixit.backend.dto.DashboardStatistiquesResponse;
import com.fixit.backend.service.DashboardService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistiques")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public DashboardStatistiquesResponse obtenirStatistiques() {
        return dashboardService.obtenirStatistiques();
    }
}

package com.fixit.backend.controller;

import com.fixit.backend.dto.AgentRequest;
import com.fixit.backend.entity.Agent;
import com.fixit.backend.service.AgentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    // CREER UN AGENT
    @PostMapping
    public ResponseEntity<?> creerAgent(
            @RequestBody AgentRequest request) {

        try {
            Agent agent = agentService.creerAgent(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "message", "Agent créé avec succès.",
                            "id", agent.getIdUtilisateur(),
                            "nom", agent.getNom(),
                            "email", agent.getEmail(),
                            "role", "AGENT"
                    )
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage())
            );
        }
    }

    // AFFICHER TOUS LES AGENTS
    @GetMapping
    public ResponseEntity<List<Agent>> obtenirTousLesAgents() {

        List<Agent> agents = agentService.obtenirTousLesAgents();

        return ResponseEntity.ok(agents);
    }
}
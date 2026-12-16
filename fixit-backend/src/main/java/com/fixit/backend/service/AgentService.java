package com.fixit.backend.service;

import com.fixit.backend.dto.AgentRequest;
import com.fixit.backend.entity.Agent;
import com.fixit.backend.repository.AgentRepository;
import com.fixit.backend.repository.UtilisateurRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

@Service
public class AgentService {

    private final AgentRepository agentRepository;
    private final UtilisateurRepository utilisateurRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public AgentService(
            AgentRepository agentRepository,
            UtilisateurRepository utilisateurRepository) {

        this.agentRepository = agentRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public Agent creerAgent(AgentRequest request) {

        if (request.getNom() == null || request.getNom().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()
                || request.getMotDePasse() == null
                || request.getMotDePasse().isBlank()) {

            throw new RuntimeException(
                    "Tous les champs sont obligatoires.");
        }

        if (utilisateurRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException(
                    "Cette adresse email est déjà utilisée.");
        }

        Agent agent = new Agent();
        agent.setNom(request.getNom());
        agent.setEmail(request.getEmail());
        agent.setMotDePasse(
                passwordEncoder.encode(request.getMotDePasse()));

        return agentRepository.save(agent);
    }

    public List<Agent> obtenirTousLesAgents() {
        return agentRepository.findAll();
    }
}
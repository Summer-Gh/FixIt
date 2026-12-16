package com.fixit.backend.service;

import com.fixit.backend.dto.InscriptionRequest;
import com.fixit.backend.entity.Citoyen;
import com.fixit.backend.repository.CitoyenRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class CitoyenService {

    private final CitoyenRepository citoyenRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public CitoyenService(CitoyenRepository citoyenRepository) {
        this.citoyenRepository = citoyenRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public Citoyen inscrire(InscriptionRequest request) {

        if (citoyenRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Cette adresse email est déjà utilisée.");
        }

        Citoyen citoyen = new Citoyen();

        citoyen.setNom(request.getNom());
        citoyen.setEmail(request.getEmail());
        citoyen.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));

        return citoyenRepository.save(citoyen);
    }
}


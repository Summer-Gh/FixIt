package com.fixit.backend;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenererHash {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String motDePasse = "admin123";

        String hash = encoder.encode(motDePasse);

        System.out.println("Mot de passe original : " + motDePasse);
        System.out.println("Mot de passe BCrypt : " + hash);
    }
}
package com.fixit.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "agents")
public class Agent extends Utilisateur {

    public Agent() {
        super();
    }
}
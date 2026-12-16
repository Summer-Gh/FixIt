package com.fixit.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "citoyens")
public class Citoyen extends Utilisateur {

    public Citoyen() {
        super();
    }
}
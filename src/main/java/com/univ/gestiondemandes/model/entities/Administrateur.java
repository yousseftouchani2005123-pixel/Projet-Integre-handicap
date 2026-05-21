package com.univ.gestiondemandes.model.entities;

import com.univ.gestiondemandes.model.enums.TypeUser;

import java.time.LocalDateTime;

public class Administrateur extends Utilisateur {

    private String poste;

    public Administrateur() {
        super(TypeUser.ADMINISTRATEUR);
    }

    public Administrateur(int id, String nom, String email, String login, String password,
                          LocalDateTime dateCreation, String poste) {
        super(id, nom, email, login, password, TypeUser.ADMINISTRATEUR, dateCreation);
        this.poste = poste;
    }

    public String getPoste()           { return poste; }
    public void setPoste(String poste) { this.poste = poste; }
}

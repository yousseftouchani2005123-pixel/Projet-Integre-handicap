package com.univ.gestiondemandes.model.entities;

import com.univ.gestiondemandes.model.enums.TypeUser;

import java.time.LocalDateTime;

public class Etudiant extends Utilisateur {

    private String numEtudiant;
    private String typeHandicap;
    private String filiere;
    private String telephone;

    public Etudiant() {
        super(TypeUser.ETUDIANT);
    }

    public Etudiant(int id, String nom, String email, String login, String password,
                    LocalDateTime dateCreation, String numEtudiant, String typeHandicap) {
        super(id, nom, email, login, password, TypeUser.ETUDIANT, dateCreation);
        this.numEtudiant = numEtudiant;
        this.typeHandicap = typeHandicap;
    }

    public String getNumEtudiant()                { return numEtudiant; }
    public void setNumEtudiant(String n)          { this.numEtudiant = n; }
    public String getTypeHandicap()               { return typeHandicap; }
    public void setTypeHandicap(String t)         { this.typeHandicap = t; }
    public String getFiliere()                    { return filiere; }
    public void setFiliere(String f)              { this.filiere = f; }
    public String getTelephone()                  { return telephone; }
    public void setTelephone(String t)            { this.telephone = t; }
}

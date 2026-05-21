package com.univ.gestiondemandes.model.entities;

import com.univ.gestiondemandes.model.enums.TypeUser;

import java.time.LocalDateTime;

public abstract class Utilisateur {

    private int id;
    private String nom;
    private String email;
    private String login;
    private String password;
    private final TypeUser typeUser;
    private boolean actif = true;
    private LocalDateTime dateCreation;

    protected Utilisateur(TypeUser typeUser) {
        this.typeUser = typeUser;
    }

    protected Utilisateur(int id, String nom, String email, String login,
                          String password, TypeUser typeUser, LocalDateTime dateCreation) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.login = login;
        this.password = password;
        this.typeUser = typeUser;
        this.dateCreation = dateCreation;
    }

    public int getId()                 { return id; }
    public void setId(int id)          { this.id = id; }
    public String getNom()             { return nom; }
    public void setNom(String nom)     { this.nom = nom; }
    public String getEmail()           { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getLogin()           { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPassword()        { return password; }
    public void setPassword(String p)  { this.password = p; }
    public TypeUser getTypeUser()      { return typeUser; }
    public boolean isActif()           { return actif; }
    public void setActif(boolean a)    { this.actif = a; }
    public LocalDateTime getDateCreation()              { return dateCreation; }
    public void setDateCreation(LocalDateTime d)        { this.dateCreation = d; }

    public String getDisplayName() {
        return nom != null ? nom : login;
    }
}

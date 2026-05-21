package com.univ.gestiondemandes.util;

import com.univ.gestiondemandes.model.entities.Administrateur;
import com.univ.gestiondemandes.model.entities.Etudiant;
import com.univ.gestiondemandes.model.entities.Utilisateur;

public final class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();
    private Utilisateur currentUser;

    private SessionManager() { }

    public static SessionManager get() { return INSTANCE; }

    public void login(Utilisateur user)  { this.currentUser = user; }
    public void logout()                 { this.currentUser = null; }
    public boolean isLoggedIn()          { return currentUser != null; }
    public Utilisateur currentUser()     { return currentUser; }

    public boolean isAdmin()             { return currentUser instanceof Administrateur; }
    public boolean isEtudiant()          { return currentUser instanceof Etudiant; }

    public Administrateur asAdmin()      { return (Administrateur) currentUser; }
    public Etudiant       asEtudiant()   { return (Etudiant)       currentUser; }
}

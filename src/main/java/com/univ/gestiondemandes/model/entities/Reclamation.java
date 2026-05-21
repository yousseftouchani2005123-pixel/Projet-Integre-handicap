package com.univ.gestiondemandes.model.entities;

import com.univ.gestiondemandes.model.enums.StatutReclamation;

import java.time.LocalDate;

public class Reclamation {

    private int id;
    private String sujet;
    private String contenu;
    private LocalDate dateCreation;
    private StatutReclamation statut;
    private int etudiantId;
    private Integer adminId;

    private String etudiantNom;
    private String numEtudiant;

    public Reclamation() { }

    public Reclamation(int id, String sujet, String contenu, LocalDate dateCreation,
                       StatutReclamation statut, int etudiantId, Integer adminId) {
        this.id = id;
        this.sujet = sujet;
        this.contenu = contenu;
        this.dateCreation = dateCreation;
        this.statut = statut;
        this.etudiantId = etudiantId;
        this.adminId = adminId;
    }

    public int                getId()                   { return id; }
    public void               setId(int id)             { this.id = id; }
    public String             getSujet()                { return sujet; }
    public void               setSujet(String s)        { this.sujet = s; }
    public String             getContenu()              { return contenu; }
    public void               setContenu(String c)      { this.contenu = c; }
    public LocalDate          getDateCreation()         { return dateCreation; }
    public void               setDateCreation(LocalDate d){ this.dateCreation = d; }
    public StatutReclamation  getStatut()               { return statut; }
    public void               setStatut(StatutReclamation s){ this.statut = s; }
    public int                getEtudiantId()           { return etudiantId; }
    public void               setEtudiantId(int e)      { this.etudiantId = e; }
    public Integer            getAdminId()              { return adminId; }
    public void               setAdminId(Integer a)     { this.adminId = a; }
    public String             getEtudiantNom()          { return etudiantNom; }
    public void               setEtudiantNom(String n)  { this.etudiantNom = n; }
    public String             getNumEtudiant()          { return numEtudiant; }
    public void               setNumEtudiant(String n)  { this.numEtudiant = n; }

    public boolean isOpen() {
        return statut != StatutReclamation.CLOTUREE && statut != StatutReclamation.RESOLUE;
    }
}

package com.univ.gestiondemandes.model.entities;

import com.univ.gestiondemandes.model.enums.Priorite;
import com.univ.gestiondemandes.model.enums.StatutDemande;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Demande {

    private int id;
    private String type;
    private String description;
    private LocalDate dateSouhaitee;
    private Priorite priorite = Priorite.MOYENNE;
    private LocalDate dateCreation;
    private StatutDemande statut;
    private int etudiantId;
    private Integer adminId;
    private List<PieceJustificative> pieces = new ArrayList<>();
    private int piecesCount;
    private String etudiantNom;
    private String numEtudiant;
    private java.time.LocalDateTime dateModification;
    private String derniereAction;

    public Demande() { }

    public Demande(int id, String type, String description, LocalDate dateCreation,
                   StatutDemande statut, int etudiantId, Integer adminId) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.dateCreation = dateCreation;
        this.statut = statut;
        this.etudiantId = etudiantId;
        this.adminId = adminId;
    }

    public int            getId()                    { return id; }
    public void           setId(int id)              { this.id = id; }
    public String         getType()                  { return type; }
    public void           setType(String type)       { this.type = type; }
    public String         getDescription()           { return description; }
    public void           setDescription(String d)   { this.description = d; }
    public LocalDate      getDateSouhaitee()         { return dateSouhaitee; }
    public void           setDateSouhaitee(LocalDate d) { this.dateSouhaitee = d; }
    public Priorite       getPriorite()              { return priorite; }
    public void           setPriorite(Priorite p)    { this.priorite = p == null ? Priorite.MOYENNE : p; }
    public LocalDate      getDateCreation()          { return dateCreation; }
    public void           setDateCreation(LocalDate d){ this.dateCreation = d; }
    public StatutDemande  getStatut()                { return statut; }
    public void           setStatut(StatutDemande s) { this.statut = s; }
    public int            getEtudiantId()            { return etudiantId; }
    public void           setEtudiantId(int e)       { this.etudiantId = e; }
    public Integer        getAdminId()               { return adminId; }
    public void           setAdminId(Integer a)      { this.adminId = a; }
    public List<PieceJustificative> getPieces()      { return pieces; }
    public void           setPieces(List<PieceJustificative> p) { this.pieces = p; }
    public int            getPiecesCount()           { return piecesCount; }
    public void           setPiecesCount(int n)      { this.piecesCount = n; }
    public String         getEtudiantNom()           { return etudiantNom; }
    public void           setEtudiantNom(String s)   { this.etudiantNom = s; }
    public String         getNumEtudiant()           { return numEtudiant; }
    public void           setNumEtudiant(String s)   { this.numEtudiant = s; }
    public java.time.LocalDateTime getDateModification()             { return dateModification; }
    public void                    setDateModification(java.time.LocalDateTime d) { this.dateModification = d; }
    public String         getDerniereAction()                 { return derniereAction; }
    public void           setDerniereAction(String s)         { this.derniereAction = s; }

    public boolean isModifiable() {
        return statut == StatutDemande.EN_ATTENTE;
    }
}

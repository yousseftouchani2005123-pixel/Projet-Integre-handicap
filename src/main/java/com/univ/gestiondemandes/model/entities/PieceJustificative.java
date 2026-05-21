package com.univ.gestiondemandes.model.entities;

public class PieceJustificative {

    private int id;
    private String nomFichier;
    private String url;
    private int demandeId;

    public PieceJustificative() { }

    public PieceJustificative(int id, String nomFichier, String url, int demandeId) {
        this.id = id;
        this.nomFichier = nomFichier;
        this.url = url;
        this.demandeId = demandeId;
    }

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }
    public String getNomFichier()            { return nomFichier; }
    public void   setNomFichier(String n)    { this.nomFichier = n; }
    public String getUrl()                   { return url; }
    public void   setUrl(String url)         { this.url = url; }
    public int    getDemandeId()             { return demandeId; }
    public void   setDemandeId(int d)        { this.demandeId = d; }
}

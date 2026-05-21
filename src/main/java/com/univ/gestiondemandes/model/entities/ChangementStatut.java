package com.univ.gestiondemandes.model.entities;

import com.univ.gestiondemandes.model.enums.CibleHistorique;

import java.time.LocalDateTime;

public class ChangementStatut {

    private int id;
    private CibleHistorique cibleType;
    private int cibleId;
    private String ancienStatut;
    private String nouveauStatut;
    private Integer adminId;
    private String commentaire;
    private LocalDateTime dateChangement;

    private String adminNom;

    public ChangementStatut() { }

    public ChangementStatut(CibleHistorique cibleType, int cibleId,
                            String ancien, String nouveau,
                            Integer adminId, String commentaire) {
        this.cibleType = cibleType;
        this.cibleId = cibleId;
        this.ancienStatut = ancien;
        this.nouveauStatut = nouveau;
        this.adminId = adminId;
        this.commentaire = commentaire;
    }

    public int             getId()                       { return id; }
    public void            setId(int id)                 { this.id = id; }
    public CibleHistorique getCibleType()                { return cibleType; }
    public void            setCibleType(CibleHistorique c){ this.cibleType = c; }
    public int             getCibleId()                  { return cibleId; }
    public void            setCibleId(int id)            { this.cibleId = id; }
    public String          getAncienStatut()             { return ancienStatut; }
    public void            setAncienStatut(String s)     { this.ancienStatut = s; }
    public String          getNouveauStatut()            { return nouveauStatut; }
    public void            setNouveauStatut(String s)    { this.nouveauStatut = s; }
    public Integer         getAdminId()                  { return adminId; }
    public void            setAdminId(Integer a)         { this.adminId = a; }
    public String          getCommentaire()              { return commentaire; }
    public void            setCommentaire(String c)      { this.commentaire = c; }
    public LocalDateTime   getDateChangement()           { return dateChangement; }
    public void            setDateChangement(LocalDateTime d){ this.dateChangement = d; }
    public String          getAdminNom()                 { return adminNom; }
    public void            setAdminNom(String n)         { this.adminNom = n; }
}

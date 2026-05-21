package com.univ.gestiondemandes.model.enums;

public enum StatutDemande {
    EN_ATTENTE("En attente",  "attente"),
    EN_COURS  ("En cours",    "encours"),
    VALIDEE   ("Validee",     "validee"),
    REJETEE   ("Rejetee",     "rejetee");

    private final String label;
    private final String cssClass;

    StatutDemande(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String label()    { return label; }
    public String cssClass() { return cssClass; }
}

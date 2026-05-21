package com.univ.gestiondemandes.model.enums;

public enum StatutReclamation {
    NOUVELLE     ("Nouvelle",      "nouvelle"),
    EN_TRAITEMENT("En traitement", "encours"),
    RESOLUE      ("Resolue",       "resolue"),
    CLOTUREE     ("Cloturee",      "cloturee");

    private final String label;
    private final String cssClass;

    StatutReclamation(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String label()    { return label; }
    public String cssClass() { return cssClass; }
}

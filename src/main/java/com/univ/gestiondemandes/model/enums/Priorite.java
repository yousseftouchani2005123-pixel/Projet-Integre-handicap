package com.univ.gestiondemandes.model.enums;

public enum Priorite {
    FAIBLE  ("Faible",  "priorite-faible"),
    MOYENNE ("Moyenne", "priorite-moyenne"),
    ELEVEE  ("Elevee",  "priorite-elevee");

    private final String label;
    private final String cssClass;

    Priorite(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String getLabel()    { return label; }
    public String getCssClass() { return cssClass; }

    @Override
    public String toString() { return label; }
}

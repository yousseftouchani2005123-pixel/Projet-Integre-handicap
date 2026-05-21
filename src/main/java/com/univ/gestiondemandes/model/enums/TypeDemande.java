package com.univ.gestiondemandes.model.enums;

import java.util.List;

public final class TypeDemande {

    public static final String TIERS_TEMPS    = "Tiers-temps examen";
    public static final String AMENAGEMENT    = "Amenagement materiel";
    public static final String ACCESSIBILITE  = "Accessibilite locaux";
    public static final String ACCOMPAGNEMENT = "Accompagnement humain";
    public static final String PEDAGOGIE      = "Adaptation pedagogique";
    public static final String AUTRE          = "Autre";

    public static final List<String> ALL = List.of(
        TIERS_TEMPS, AMENAGEMENT, ACCESSIBILITE, ACCOMPAGNEMENT, PEDAGOGIE, AUTRE
    );

    private TypeDemande() { }
}

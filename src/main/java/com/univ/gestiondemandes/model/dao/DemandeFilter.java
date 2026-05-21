package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.enums.StatutDemande;

import java.time.LocalDate;

public record DemandeFilter(
    StatutDemande statut,
    String        type,
    Integer       etudiantId,
    LocalDate     from,
    LocalDate     to
) {
    public static DemandeFilter empty() {
        return new DemandeFilter(null, null, null, null, null);
    }
}

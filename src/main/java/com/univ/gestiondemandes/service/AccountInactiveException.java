package com.univ.gestiondemandes.service;

public class AccountInactiveException extends RuntimeException {
    public AccountInactiveException() {
        super("Compte en attente de validation par l'administrateur.");
    }
}

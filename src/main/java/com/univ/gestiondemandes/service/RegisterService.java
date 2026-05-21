package com.univ.gestiondemandes.service;

import com.univ.gestiondemandes.model.dao.UtilisateurDAO;
import com.univ.gestiondemandes.model.dao.UtilisateurDAOImpl;
import com.univ.gestiondemandes.model.entities.Etudiant;
import com.univ.gestiondemandes.util.ConfigLoader;
import com.univ.gestiondemandes.util.PasswordHasher;
import com.univ.gestiondemandes.util.Validators;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class RegisterService {

    private static final Pattern NUM_ETUDIANT_PATTERN = Pattern.compile("^E\\d{7}$");
    private static final Pattern PASSWORD_PATTERN     = Pattern.compile("^(?=.*[A-Z])(?=.*\\d).{8,}$");

    private final UtilisateurDAO dao;
    private final String allowedDomain;

    public RegisterService() {
        this(new UtilisateurDAOImpl(),
             ConfigLoader.get("auth.allowed-domain", "uir.ac.ma"));
    }

    public RegisterService(UtilisateurDAO dao, String allowedDomain) {
        this.dao = dao;
        this.allowedDomain = allowedDomain == null ? "uir.ac.ma" : allowedDomain.toLowerCase();
    }

    public String getAllowedDomain() { return allowedDomain; }

    public RegisterResult register(RegisterRequest req) {
        List<String> errors = validate(req);
        if (!errors.isEmpty()) return RegisterResult.failure(errors);

        try {
            if (dao.existsByEmail(req.email()))                errors.add("Cet email est deja utilise.");
            if (dao.existsByLogin(req.login()))                errors.add("Cet identifiant (login) est deja pris.");
            if (dao.existsByNumEtudiant(req.numEtudiant()))    errors.add("Ce numero etudiant est deja enregistre.");
            if (!errors.isEmpty()) return RegisterResult.failure(errors);

            Etudiant e = new Etudiant();
            e.setNom(req.nom().trim());
            e.setEmail(req.email().trim().toLowerCase());
            e.setLogin(req.login().trim());
            e.setNumEtudiant(req.numEtudiant().trim().toUpperCase());
            e.setTypeHandicap(req.typeHandicap());

            String hash = PasswordHasher.hash(req.password());

            int newId = dao.insertEtudiant(e, hash, false);
            return RegisterResult.success(newId);
        } catch (SQLException ex) {
            return RegisterResult.failure(List.of(
                "Erreur de base de donnees : " + ex.getMessage()));
        }
    }

    private List<String> validate(RegisterRequest req) {
        List<String> errors = new ArrayList<>();

        if (Validators.isBlank(req.nom()) || req.nom().trim().length() < 2) {
            errors.add("Nom complet : minimum 2 caracteres.");
        }
        if (!Validators.isValidEmail(req.email())) {
            errors.add("Email : format invalide.");
        } else if (!req.email().trim().toLowerCase().endsWith("@" + allowedDomain)) {
            errors.add("Email : seuls les emails @" + allowedDomain + " sont autorises pour l'inscription etudiant.");
        }
        if (Validators.isBlank(req.login()) || req.login().trim().length() < 3) {
            errors.add("Identifiant (login) : minimum 3 caracteres.");
        }
        if (Validators.isBlank(req.numEtudiant())
            || !NUM_ETUDIANT_PATTERN.matcher(req.numEtudiant().trim().toUpperCase()).matches()) {
            errors.add("Numero etudiant : format attendu E + 7 chiffres (ex : E2024001).");
        }
        if (Validators.isBlank(req.typeHandicap())) {
            errors.add("Type de handicap : selection obligatoire.");
        }
        if (req.password() == null || !PASSWORD_PATTERN.matcher(req.password()).matches()) {
            errors.add("Mot de passe : minimum 8 caracteres, dont 1 majuscule et 1 chiffre.");
        }
        if (req.password() != null && !req.password().equals(req.passwordConfirm())) {
            errors.add("Confirmation du mot de passe : ne correspond pas.");
        }
        return errors;
    }

    public record RegisterRequest(
        String nom,
        String email,
        String login,
        String numEtudiant,
        String typeHandicap,
        String password,
        String passwordConfirm
    ) { }

    public static final class RegisterResult {
        private final boolean success;
        private final int newUserId;
        private final List<String> errors;

        private RegisterResult(boolean success, int id, List<String> errors) {
            this.success = success;
            this.newUserId = id;
            this.errors = errors == null ? List.of() : List.copyOf(errors);
        }

        public static RegisterResult success(int id) { return new RegisterResult(true, id, List.of()); }
        public static RegisterResult failure(List<String> errors) { return new RegisterResult(false, -1, errors); }

        public boolean isSuccess()       { return success; }
        public int getNewUserId()        { return newUserId; }
        public List<String> getErrors()  { return errors; }
    }
}

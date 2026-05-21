package com.univ.gestiondemandes.controller;

import com.univ.gestiondemandes.model.dao.UtilisateurDAO;
import com.univ.gestiondemandes.model.dao.UtilisateurDAOImpl;
import com.univ.gestiondemandes.model.entities.Administrateur;
import com.univ.gestiondemandes.model.entities.Etudiant;
import com.univ.gestiondemandes.model.entities.Utilisateur;
import com.univ.gestiondemandes.model.enums.TypeUser;
import com.univ.gestiondemandes.util.PasswordHasher;
import com.univ.gestiondemandes.util.Validators;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CompteFormController {

    private static final Logger LOGGER = Logger.getLogger(CompteFormController.class.getName());
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Z])(?=.*\\d).{8,}$");

    @FXML private Label titleLabel;
    @FXML private VBox roleBox;
    @FXML private Button btnRoleEtudiant;
    @FXML private Button btnRoleAdmin;

    @FXML private TextField nomField;
    @FXML private TextField loginField;
    @FXML private TextField emailField;

    @FXML private VBox etudiantBox;
    @FXML private TextField numEtudiantField;
    @FXML private ComboBox<String> typeHandicapCombo;
    @FXML private TextField filiereField;
    @FXML private TextField telephoneField;

    @FXML private VBox adminBox;
    @FXML private TextField posteField;

    @FXML private Label passwordHelpLabel;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField passwordConfirmField;
    @FXML private CheckBox actifCheck;

    @FXML private Label errorLabel;
    @FXML private Button submitBtn;

    private final UtilisateurDAO dao = new UtilisateurDAOImpl();

    private Utilisateur editing;
    private TypeUser    role = TypeUser.ETUDIANT;
    private boolean     submitted;

    @FXML
    private void initialize() {
        typeHandicapCombo.setItems(FXCollections.observableArrayList(
            "Moteur", "Visuel", "Auditif", "Cognitif", "Autre"));
        hideError();
        updateRoleUI();
    }

    public boolean isSubmitted() { return submitted; }

    public void prepare(Utilisateur toEdit) {
        this.editing = toEdit;
        if (toEdit == null) {
            titleLabel.setText("Creer un compte");
            submitBtn.setText("Creer le compte");
            passwordHelpLabel.setText("Mot de passe : au moins 8 caracteres, dont 1 majuscule et 1 chiffre.");
            actifCheck.setSelected(true);
        } else {
            titleLabel.setText("Modifier le compte #" + toEdit.getId());
            submitBtn.setText("Enregistrer");
            passwordHelpLabel.setText("Laissez vide pour conserver le mot de passe actuel.");

            roleBox.setVisible(false);
            roleBox.setManaged(false);
            role = toEdit.getTypeUser();

            nomField.setText(toEdit.getNom());
            loginField.setText(toEdit.getLogin());
            emailField.setText(toEdit.getEmail());
            actifCheck.setSelected(toEdit.isActif());

            if (toEdit instanceof Etudiant e) {
                numEtudiantField.setText(e.getNumEtudiant());
                typeHandicapCombo.setValue(e.getTypeHandicap());
                filiereField.setText(e.getFiliere() != null ? e.getFiliere() : "");
                telephoneField.setText(e.getTelephone() != null ? e.getTelephone() : "");
            } else if (toEdit instanceof Administrateur a) {
                posteField.setText(a.getPoste());
            }
        }
        updateRoleUI();
    }

    @FXML private void handleRoleEtudiant() { role = TypeUser.ETUDIANT;      updateRoleUI(); }
    @FXML private void handleRoleAdmin()    { role = TypeUser.ADMINISTRATEUR; updateRoleUI(); }

    private void updateRoleUI() {
        boolean isEt = role == TypeUser.ETUDIANT;
        setVisible(etudiantBox, isEt);
        setVisible(adminBox, !isEt);

        btnRoleEtudiant.getStyleClass().remove("active");
        btnRoleAdmin.getStyleClass().remove("active");
        if (isEt) btnRoleEtudiant.getStyleClass().add("active");
        else      btnRoleAdmin.getStyleClass().add("active");
    }

    @FXML
    private void handleSubmit() {
        hideError();
        String nom   = trim(nomField.getText());
        String login = trim(loginField.getText());
        String email = trim(emailField.getText());

        if (Validators.isBlank(nom))           { showError("Le nom est requis."); return; }
        if (Validators.isBlank(login))         { showError("Le login est requis."); return; }
        if (Validators.isBlank(email))         { showError("L'email est requis."); return; }
        if (!Validators.isValidEmail(email))   { showError("Format d'email invalide."); return; }

        String pwd = passwordField.getText();
        String cfm = passwordConfirmField.getText();

        if (editing == null) {
            if (Validators.isBlank(pwd))                    { showError("Mot de passe requis."); return; }
            if (!PASSWORD_PATTERN.matcher(pwd).matches())   { showError("Mot de passe : min 8 chars, 1 maj, 1 chiffre."); return; }
            if (!pwd.equals(cfm))                           { showError("La confirmation ne correspond pas."); return; }
        } else if (!Validators.isBlank(pwd)) {
            if (!PASSWORD_PATTERN.matcher(pwd).matches())   { showError("Nouveau mdp : min 8 chars, 1 maj, 1 chiffre."); return; }
            if (!pwd.equals(cfm))                           { showError("La confirmation ne correspond pas."); return; }
        }

        String numEt = trim(numEtudiantField.getText());
        String hand  = trim(typeHandicapCombo.getEditor() != null && typeHandicapCombo.isEditable()
            ? typeHandicapCombo.getEditor().getText()
            : typeHandicapCombo.getValue());
        String poste = trim(posteField.getText());

        if (role == TypeUser.ETUDIANT) {
            if (Validators.isBlank(numEt))      { showError("Numero etudiant requis."); return; }
            if (Validators.isBlank(hand))       { showError("Type de handicap requis."); return; }
        } else {
            if (Validators.isBlank(poste))      { showError("Poste requis pour un administrateur."); return; }
        }

        submitBtn.setDisable(true);
        try {
            if (editing == null || !email.equalsIgnoreCase(editing.getEmail())) {
                if (dao.existsByEmail(email)) { showError("Cet email est deja utilise."); return; }
            }
            if (editing == null || !login.equals(editing.getLogin())) {
                if (dao.existsByLogin(login)) { showError("Cet identifiant est deja pris."); return; }
            }
            if (role == TypeUser.ETUDIANT) {
                String oldNum = (editing instanceof Etudiant e) ? e.getNumEtudiant() : null;
                if (oldNum == null || !numEt.equalsIgnoreCase(oldNum)) {
                    if (dao.existsByNumEtudiant(numEt)) { showError("Ce numero etudiant est deja pris."); return; }
                }
            }

            if (editing == null) {
                createNew(nom, login, email, pwd, numEt, hand, poste);
            } else {
                updateExisting(nom, login, email, pwd, numEt, hand, poste);
            }
            submitted = true;
            close();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Echec sauvegarde compte", e);
            showError("Erreur BD : " + e.getMessage());
        } finally {
            submitBtn.setDisable(false);
        }
    }

    private void createNew(String nom, String login, String email, String pwd,
                            String numEt, String hand, String poste) throws SQLException {
        String hash = PasswordHasher.hash(pwd);
        if (role == TypeUser.ETUDIANT) {
            Etudiant e = new Etudiant();
            e.setNom(nom); e.setEmail(email); e.setLogin(login);
            e.setNumEtudiant(numEt); e.setTypeHandicap(hand);
            e.setFiliere(emptyToNull(trim(filiereField.getText())));
            e.setTelephone(emptyToNull(trim(telephoneField.getText())));
            dao.insertEtudiant(e, hash, actifCheck.isSelected());
        } else {
            Administrateur a = new Administrateur();
            a.setNom(nom); a.setEmail(email); a.setLogin(login);
            a.setPoste(poste);
            int id = dao.insertAdministrateur(a, hash);
            if (!actifCheck.isSelected()) dao.setActif(id, false);
        }
    }

    private void updateExisting(String nom, String login, String email, String pwd,
                                 String numEt, String hand, String poste) throws SQLException {

        editing.setNom(nom);
        editing.setLogin(login);
        editing.setEmail(email);
        if (editing instanceof Etudiant e) {
            e.setNumEtudiant(numEt);
            e.setTypeHandicap(hand);
            e.setFiliere(emptyToNull(trim(filiereField.getText())));
            e.setTelephone(emptyToNull(trim(telephoneField.getText())));
        } else if (editing instanceof Administrateur a) {
            a.setPoste(poste);
        }
        if (!dao.update(editing)) {
            showError("Aucune modification appliquee.");
            return;
        }

        if (!Validators.isBlank(pwd)) {
            dao.updatePassword(editing.getId(), PasswordHasher.hash(pwd));
        }

        if (editing.isActif() != actifCheck.isSelected()) {
            dao.setActif(editing.getId(), actifCheck.isSelected());
        }
    }

    @FXML
    private void handleCancel() {
        submitted = false;
        close();
    }

    private void close() {
        Stage s = (Stage) submitBtn.getScene().getWindow();
        s.close();
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
    private static String emptyToNull(String s) { return (s == null || s.isBlank()) ? null : s; }

    private void showError(String m) {
        errorLabel.setText(m);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private static void setVisible(Node n, boolean v) {
        if (n == null) return;
        n.setVisible(v);
        n.setManaged(v);
    }
}

package cm.uny.notes.controller;

import cm.uny.notes.dao.UtilisateurDAO;
import cm.uny.notes.model.Utilisateur;
import cm.uny.notes.service.ServiceAuthentification;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import at.favre.lib.crypto.bcrypt.BCrypt;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class ParametresController implements Initializable {

    @FXML private Label lblUtilisateurActuel;
    @FXML private Label lblRole;
    @FXML private PasswordField champAncienMdp;
    @FXML private PasswordField champNouveauMdp;
    @FXML private PasswordField champConfirmerMdp;
    @FXML private Button btnChangerMdp;

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private Utilisateur utilisateurConnecte;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        utilisateurConnecte = ServiceAuthentification.getUtilisateurConnecte();
        if (utilisateurConnecte != null) {
            lblUtilisateurActuel.setText(utilisateurConnecte.getNomComplet() + " (" + utilisateurConnecte.getNomUtilisateur() + ")");
            lblRole.setText("Rôle : " + utilisateurConnecte.getRoleLibelle());
        }

        btnChangerMdp.setOnAction(e -> changerMotDePasse());
    }

    private void changerMotDePasse() {
        String ancien = champAncienMdp.getText();
        String nouveau = champNouveauMdp.getText();
        String confirmation = champConfirmerMdp.getText();

        if (ancien.isBlank() || nouveau.isBlank() || confirmation.isBlank()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs incomplets", "Veuillez remplir tous les champs.");
            return;
        }

        if (!nouveau.equals(confirmation)) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Le nouveau mot de passe et la confirmation ne correspondent pas.");
            return;
        }

        Optional<Utilisateur> completOpt = utilisateurDAO.trouverParNomUtilisateur(utilisateurConnecte.getNomUtilisateur());
        
        if (completOpt.isPresent()) {
            Utilisateur complet = completOpt.get();
            BCrypt.Result res = BCrypt.verifyer().verify(ancien.toCharArray(), complet.getMotDePasse());

            if (res.verified) {
                String hash = BCrypt.withDefaults().hashToString(12, nouveau.toCharArray());
                if (utilisateurDAO.mettreAJourMotDePasse(complet.getId(), hash)) {
                    afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Mot de passe modifié avec succès.");
                    champAncienMdp.clear();
                    champNouveauMdp.clear();
                    champConfirmerMdp.clear();
                } else {
                    afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Échec de la mise à jour en base de données.");
                }
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "L'ancien mot de passe est incorrect.");
            }
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Utilisateur introuvable en base.");
        }
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alerte = new Alert(type);
        alerte.setTitle(titre);
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}

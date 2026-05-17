package cm.uny.notes.controller;

import cm.uny.notes.Main;
import cm.uny.notes.model.Utilisateur;
import cm.uny.notes.service.ServiceAuthentification;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Logger;

/**
 * Contrôleur de l'écran de connexion.
 * Gère l'authentification et la navigation vers le tableau de bord.
 */
public class ConnexionController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(ConnexionController.class.getName());

    @FXML private TextField champNomUtilisateur;
    @FXML private PasswordField champMotDePasse;
    @FXML private ComboBox<String> cbRole;
    @FXML private Button btnConnexion;
    @FXML private Label lblErreur;
    @FXML private VBox panneauFormulaire;
    @FXML private Label lblTitre;
    @FXML private Label lblSousTitre;

    private final ServiceAuthentification serviceAuth = new ServiceAuthentification();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Pré-remplir les rôles disponibles
        cbRole.getItems().addAll("Administrateur", "Enseignant", "Étudiant");
        cbRole.setValue("Administrateur");

        lblErreur.setVisible(false);

        // Connexion au clic ou avec la touche Entrée
        champMotDePasse.setOnAction(e -> seConnecter());
        btnConnexion.setOnAction(e -> seConnecter());

        // Animation d'apparition du formulaire
        panneauFormulaire.setOpacity(0);
        Timeline anim = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(panneauFormulaire.opacityProperty(), 0)),
            new KeyFrame(Duration.millis(700), new KeyValue(panneauFormulaire.opacityProperty(), 1))
        );
        anim.play();
    }

    @FXML
    private void seConnecter() {
        String nomUtilisateur = champNomUtilisateur.getText().trim();
        String motDePasse = champMotDePasse.getText();

        // Validation des champs
        if (nomUtilisateur.isBlank() || motDePasse.isBlank()) {
            afficherErreur("Veuillez remplir tous les champs.");
            return;
        }

        // Désactiver le bouton pendant la vérification
        btnConnexion.setDisable(true);
        btnConnexion.setText("Vérification...");

        Optional<Utilisateur> optUtil = serviceAuth.connecter(nomUtilisateur, motDePasse);

        if (optUtil.isPresent()) {
            Utilisateur utilisateur = optUtil.get();
            LOGGER.info("Connexion réussie : " + utilisateur.getNomComplet());
            lblErreur.setVisible(false);
            Main.chargerEcran("/cm/uny/notes/fxml/tableau_de_bord.fxml",
                "Tableau de Bord – " + utilisateur.getNomComplet());
        } else {
            afficherErreur("Identifiants incorrects. Veuillez réessayer.");
            animerSecousse(panneauFormulaire);
            btnConnexion.setDisable(false);
            btnConnexion.setText("Se Connecter");
            champMotDePasse.clear();
        }
    }

    /**
     * Anime le formulaire avec un effet de "secousse" en cas d'erreur.
     */
    private void animerSecousse(VBox panneau) {
        double posOrigine = panneau.getTranslateX();
        Timeline secousse = new Timeline(
            new KeyFrame(Duration.millis(0),  new KeyValue(panneau.translateXProperty(), posOrigine)),
            new KeyFrame(Duration.millis(80), new KeyValue(panneau.translateXProperty(), posOrigine - 15)),
            new KeyFrame(Duration.millis(160),new KeyValue(panneau.translateXProperty(), posOrigine + 15)),
            new KeyFrame(Duration.millis(240),new KeyValue(panneau.translateXProperty(), posOrigine - 10)),
            new KeyFrame(Duration.millis(320),new KeyValue(panneau.translateXProperty(), posOrigine + 10)),
            new KeyFrame(Duration.millis(400),new KeyValue(panneau.translateXProperty(), posOrigine))
        );
        secousse.play();
    }

    private void afficherErreur(String message) {
        lblErreur.setText("⚠  " + message);
        lblErreur.setVisible(true);
    }
}

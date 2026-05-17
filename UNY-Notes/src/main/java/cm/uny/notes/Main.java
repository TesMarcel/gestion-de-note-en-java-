package cm.uny.notes;

import cm.uny.notes.util.GestionnaireDB;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.IOException;
import java.util.logging.Logger;

/**
 * Point d'entrée principal de l'application UNY-Notes.
 * Initialise la base de données et charge l'écran de connexion.
 */
public class Main extends Application {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static Stage stagePrincipal;

    @Override
    public void start(Stage stage) {
        stagePrincipal = stage;

        // Initialisation de la base de données
        try {
            GestionnaireDB.getInstance();
            LOGGER.info("Base de données initialisée avec succès.");
        } catch (Exception e) {
            LOGGER.severe("Erreur critique lors de l'initialisation de la BDD : " + e.getMessage());
            System.exit(1);
        }

        // Chargement de l'écran de connexion
        chargerEcran("/cm/uny/notes/fxml/connexion.fxml", "Connexion – UNY-Notes");

        // Configuration de la fenêtre principale
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setTitle("UNY-Notes – Université de Yaoundé I");
        stage.show();

        LOGGER.info("Application UNY-Notes démarrée.");
    }

    /**
     * Charge et affiche un écran FXML avec une animation de fondu.
     *
     * @param cheminFxml chemin FXML (ressource)
     * @param titre      titre de la fenêtre
     */
    public static void chargerEcran(String cheminFxml, String titre) {
        try {
            FXMLLoader chargeur = new FXMLLoader(Main.class.getResource(cheminFxml));
            Parent racine = chargeur.load();

            // Animation de transition
            FadeTransition fondu = new FadeTransition(Duration.millis(400), racine);
            fondu.setFromValue(0.0);
            fondu.setToValue(1.0);

            Scene scene;
            if (stagePrincipal.getScene() == null) {
                scene = new Scene(racine, 1280, 800);
                scene.getStylesheets().add(
                    Main.class.getResource("/cm/uny/notes/css/styles.css").toExternalForm()
                );
                stagePrincipal.setScene(scene);
                // Centrer sur l'écran
                var ecran = Screen.getPrimary().getVisualBounds();
                stagePrincipal.setX((ecran.getWidth() - 1280) / 2);
                stagePrincipal.setY((ecran.getHeight() - 800) / 2);
            } else {
                stagePrincipal.getScene().setRoot(racine);
            }

            stagePrincipal.setTitle(titre + " – UNY-Notes");
            fondu.play();
        } catch (IOException e) {
            LOGGER.severe("Impossible de charger l'écran : " + cheminFxml + " → " + e.getMessage());
            throw new RuntimeException("Erreur de chargement de l'écran.", e);
        }
    }

    public static Stage getStagePrincipal() {
        return stagePrincipal;
    }

    @Override
    public void stop() {
        // Fermer proprement la connexion BDD à la sortie
        GestionnaireDB.getInstance().fermer();
        LOGGER.info("Application UNY-Notes fermée.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}

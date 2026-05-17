package cm.uny.notes.controller;

import cm.uny.notes.Main;
import cm.uny.notes.dao.EtudiantDAO;
import cm.uny.notes.dao.NoteDAO;
import cm.uny.notes.model.Utilisateur;
import cm.uny.notes.service.ServiceAuthentification;
import cm.uny.notes.service.ServiceNotes;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class TableauDeBordController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(TableauDeBordController.class.getName());

    @FXML private BorderPane rootPane;
    @FXML private Button btnAccueil;

    // ── Cartes statistiques ─────────────────────────────────────────
    @FXML private Label lblNombreEtudiants;
    @FXML private Label lblMoyenneGenerale;
    @FXML private Label lblNombreMatieres;
    @FXML private Label lblNotesEnAttente;

    // ── Infos utilisateur ───────────────────────────────────────────
    @FXML private Label lblNomUtilisateur;
    @FXML private Label lblRoleUtilisateur;
    @FXML private Label lblSalutation;

    // ── Navigation latérale ─────────────────────────────────────────
    @FXML private VBox barreNavigation;
    @FXML private Button btnEtudiants;
    @FXML private Button btnEnseignants;
    @FXML private Button btnNotes;
    @FXML private Button btnRapports;
    @FXML private Button btnParametres;
    @FXML private Button btnDeconnexion;

    // ── Zone centrale ────────────────────────────────────────────────
    @FXML private VBox zoneContenu;
    @FXML private Label lblBienvenue;

    private javafx.scene.Node vueAccueil;

    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final NoteDAO noteDAO = new NoteDAO();
    private final ServiceNotes serviceNotes = new ServiceNotes();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        vueAccueil = rootPane.getCenter();

        Utilisateur connecte = ServiceAuthentification.getUtilisateurConnecte();
        if (connecte != null) {
            lblNomUtilisateur.setText(connecte.getNomComplet());
            lblRoleUtilisateur.setText(connecte.getRoleLibelle());
            lblSalutation.setText("Bonjour, " + connecte.getNomComplet().split(" ")[0] + " \uD83D\uDC4B");

            configurerInterfaceParRole(connecte.getRole());
        }

        configurerNavigation();
    }

    private void configurerInterfaceParRole(Utilisateur.Role role) {
        if (role == Utilisateur.Role.ADMIN) {
            chargerStatistiques();
        } else if (role == Utilisateur.Role.ENSEIGNANT) {
            // Un enseignant n'a accès qu'à ses matières/notes et ses paramètres
            barreNavigation.getChildren().remove(btnEtudiants);
            barreNavigation.getChildren().remove(btnEnseignants);
            barreNavigation.getChildren().remove(btnNotes);
            barreNavigation.getChildren().remove(btnRapports);
            btnAccueil.setText("\uD83D\uDCDA  Mes Matières");
            naviguer("/cm/uny/notes/fxml/espace_enseignant.fxml", "Espace Enseignant", btnAccueil);
        } else if (role == Utilisateur.Role.ETUDIANT) {
            // Un étudiant n'a accès qu'à son bulletin et ses paramètres
            barreNavigation.getChildren().remove(btnEtudiants);
            barreNavigation.getChildren().remove(btnEnseignants);
            barreNavigation.getChildren().remove(btnNotes);
            barreNavigation.getChildren().remove(btnRapports);
            btnAccueil.setText("\uD83D\uDCC4  Mon Profil");
            naviguer("/cm/uny/notes/fxml/espace_etudiant.fxml", "Espace Étudiant", btnAccueil);
        }
    }

    private void chargerStatistiques() {
        if (!ServiceAuthentification.estAdmin()) return;

        int nbEtudiants = etudiantDAO.compter();
        double moyenne = serviceNotes.obtenirMoyenneGenerale();
        int notesAttente = serviceNotes.obtenirNotesEnAttente();

        animerCompteur(lblNombreEtudiants, nbEtudiants, "");
        animerDouble(lblMoyenneGenerale, moyenne, "/20");
        animerCompteur(lblNotesEnAttente, notesAttente, "");
        lblNombreMatieres.setText("–");
    }

    private void animerCompteur(Label label, int cible, String suffixe) {
        final int[] compteur = {0};
        Timeline anim = new Timeline(
            new KeyFrame(Duration.millis(1200), e -> {}),
            new KeyFrame(Duration.ZERO, e -> label.setText("0" + suffixe))
        );
        Timeline increment = new Timeline();
        int pas = Math.max(1, cible / 20);
        for (int i = 0; i <= cible; i += pas) {
            final int val = Math.min(i, cible);
            increment.getKeyFrames().add(
                new KeyFrame(Duration.millis(50L * (val / Math.max(1, pas))),
                    e -> label.setText(val + suffixe))
            );
        }
        increment.getKeyFrames().add(new KeyFrame(Duration.millis(1200),
            e -> label.setText(cible + suffixe)));
        increment.play();
    }

    private void animerDouble(Label label, double cible, String suffixe) {
        label.setText(String.format("%.2f%s", cible, suffixe));
    }

    private void configurerNavigation() {
        btnAccueil.getStyleClass().add("nav-btn-actif");

        btnAccueil.setOnAction(e -> {
            Utilisateur connecte = ServiceAuthentification.getUtilisateurConnecte();
            if (connecte != null) {
                if (connecte.getRole() == Utilisateur.Role.ADMIN) {
                    rootPane.setCenter(vueAccueil);
                    chargerStatistiques();
                    activerBouton(btnAccueil);
                } else if (connecte.getRole() == Utilisateur.Role.ENSEIGNANT) {
                    naviguer("/cm/uny/notes/fxml/espace_enseignant.fxml", "Espace Enseignant", btnAccueil);
                } else if (connecte.getRole() == Utilisateur.Role.ETUDIANT) {
                    naviguer("/cm/uny/notes/fxml/espace_etudiant.fxml", "Espace Étudiant", btnAccueil);
                }
            }
        });

        if (ServiceAuthentification.estAdmin()) {
            btnEtudiants.setOnAction(e -> naviguer("/cm/uny/notes/fxml/etudiants.fxml", "Étudiants", btnEtudiants));
            btnEnseignants.setOnAction(e -> naviguer("/cm/uny/notes/fxml/enseignants.fxml", "Enseignants", btnEnseignants));
            btnNotes.setOnAction(e -> naviguer("/cm/uny/notes/fxml/notes.fxml", "Gestion des Notes", btnNotes));
            btnRapports.setOnAction(e -> naviguer("/cm/uny/notes/fxml/rapports.fxml", "Rapports & Bulletins", btnRapports));
        }
        
        btnParametres.setOnAction(e -> naviguer("/cm/uny/notes/fxml/parametres.fxml", "Paramètres", btnParametres));
        btnDeconnexion.setOnAction(e -> seDeconnecter());
    }


    private void activerBouton(Button btnActif) {
        barreNavigation.getChildren().stream()
            .filter(n -> n instanceof Button && n != btnDeconnexion)
            .forEach(n -> n.getStyleClass().remove("nav-btn-actif"));
        btnActif.getStyleClass().add("nav-btn-actif");
    }

    private void naviguer(String cheminFxml, String titre, Button btnActif) {
        activerBouton(btnActif);
        try {
            javafx.scene.Parent vue = javafx.fxml.FXMLLoader.load(getClass().getResource(cheminFxml));
            rootPane.setCenter(vue);
            
            FadeTransition fondu = new FadeTransition(Duration.millis(300), vue);
            fondu.setFromValue(0);
            fondu.setToValue(1);
            fondu.play();
        } catch (java.io.IOException e) {
            LOGGER.severe("Erreur chargement sous-vue: " + e.getMessage());
        }
    }

    @FXML
    private void seDeconnecter() {
        ServiceAuthentification.deconnecter();
        Main.chargerEcran("/cm/uny/notes/fxml/connexion.fxml", "Connexion");
        LOGGER.info("Déconnexion effectuée.");
    }
}


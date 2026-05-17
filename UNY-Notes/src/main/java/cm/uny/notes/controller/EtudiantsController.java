package cm.uny.notes.controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
import cm.uny.notes.dao.EtudiantDAO;
import cm.uny.notes.dao.UtilisateurDAO;
import cm.uny.notes.model.Etudiant;
import cm.uny.notes.model.Utilisateur;
import cm.uny.notes.service.ServiceExcel;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Contrôleur de la vue de gestion des étudiants.
 */
public class EtudiantsController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(EtudiantsController.class.getName());

    @FXML private TextField champRecherche;
    @FXML private ComboBox<String> cbFiliere;
    @FXML private Button btnAjouter;
    @FXML private Button btnImporterExcel;
    @FXML private Button btnExporterExcel;
    @FXML private Label lblTotal;

    @FXML private TableView<Etudiant> tableEtudiants;
    @FXML private TableColumn<Etudiant, String> colMatricule;
    @FXML private TableColumn<Etudiant, String> colNom;
    @FXML private TableColumn<Etudiant, String> colPrenom;
    @FXML private TableColumn<Etudiant, String> colIdentifiant;
    @FXML private TableColumn<Etudiant, String> colFiliere;
    @FXML private TableColumn<Etudiant, Integer> colAnnee;
    @FXML private TableColumn<Etudiant, String> colEmail;
    @FXML private TableColumn<Etudiant, String> colActions;

    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final ObservableList<Etudiant> listeEtudiants = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerEtudiants();

        champRecherche.textProperty().addListener((obs, anc, nouv) -> filtrerEtudiants(nouv));
        cbFiliere.getItems().addAll("Toutes les filières", "Informatique – LICENCE", "Mathématiques – LICENCE");
        cbFiliere.setValue("Toutes les filières");
        cbFiliere.setOnAction(e -> chargerEtudiants());

        btnAjouter.setOnAction(e -> afficherFormulaireAjout());
        btnImporterExcel.setOnAction(e -> importerDepuisExcel());
        btnExporterExcel.setOnAction(e -> exporterVersExcel());
    }

    private void configurerColonnes() {
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colIdentifiant.setCellValueFactory(new PropertyValueFactory<>("nomUtilisateur"));
        colFiliere.setCellValueFactory(new PropertyValueFactory<>("filiereLibelle"));
        colAnnee.setCellValueFactory(new PropertyValueFactory<>("anneeEtude"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Colonne d'actions (boutons Modifier / Supprimer)
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnModifier = new Button("✎ Modifier");
            private final Button btnSupprimer = new Button("✕ Supprimer");

            {
                btnModifier.getStyleClass().add("btn-modifier");
                btnSupprimer.getStyleClass().add("btn-supprimer");
                btnModifier.setOnAction(e -> {
                    Etudiant etudiant = getTableView().getItems().get(getIndex());
                    afficherFormulaireModification(etudiant);
                });
                btnSupprimer.setOnAction(e -> {
                    Etudiant etudiant = getTableView().getItems().get(getIndex());
                    supprimerEtudiant(etudiant);
                });
            }

            @Override
            protected void updateItem(String item, boolean vide) {
                super.updateItem(item, vide);
                if (vide) {
                    setGraphic(null);
                } else {
                    javafx.scene.layout.HBox boite = new javafx.scene.layout.HBox(8, btnModifier, btnSupprimer);
                    setGraphic(boite);
                }
            }
        });

        tableEtudiants.setItems(listeEtudiants);
    }

    private void chargerEtudiants() {
        listeEtudiants.clear();
        listeEtudiants.addAll(etudiantDAO.obtenirTous());
        lblTotal.setText("Total : " + listeEtudiants.size() + " étudiant(s)");
    }

    private void filtrerEtudiants(String terme) {
        if (terme == null || terme.isBlank()) {
            chargerEtudiants();
            return;
        }
        listeEtudiants.clear();
        listeEtudiants.addAll(etudiantDAO.rechercher(terme));
        lblTotal.setText("Résultats : " + listeEtudiants.size() + " étudiant(s)");
    }

    private void afficherFormulaireAjout() {
        Dialog<Etudiant> dialog = creerDialogEtudiant(null);
        Optional<Etudiant> resultat = dialog.showAndWait();
        resultat.ifPresent(e -> {
            // 1. Créer d'abord le compte utilisateur
            Utilisateur u = new Utilisateur();
            u.setNomUtilisateur(e.getNomUtilisateur());
            
            // Hachage sécurisé du mot de passe par défaut
            String hash = BCrypt.withDefaults().hashToString(12, "admin123".toCharArray());
            u.setMotDePasse(hash);
            
            u.setRole(Utilisateur.Role.ETUDIANT);
            u.setNomComplet(e.getNomComplet());
            u.setEmail(e.getEmail());

            int uid = utilisateurDAO.creer(u);
            if (uid > 0) {
                e.setUtilisateurId(uid);
                // 2. Créer l'étudiant
                if (etudiantDAO.creer(e)) {
                    chargerEtudiants();
                    afficherAlerte(Alert.AlertType.INFORMATION, "Succès",
                        "Étudiant " + e.getNomComplet() + " ajouté avec succès.\nIdentifiant : " + e.getNomUtilisateur());
                } else {
                    afficherAlerte(Alert.AlertType.ERROR, "Erreur", "L'utilisateur a été créé mais pas le profil étudiant.");
                }
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur de compte", "L'identifiant est déjà pris ou invalide.");
            }
        });
    }

    private void afficherFormulaireModification(Etudiant etudiant) {
        Dialog<Etudiant> dialog = creerDialogEtudiant(etudiant);
        Optional<Etudiant> resultat = dialog.showAndWait();
        resultat.ifPresent(e -> {
            e.setId(etudiant.getId());
            e.setUtilisateurId(etudiant.getUtilisateurId());
            if (etudiantDAO.mettreAJour(e)) {
                chargerEtudiants();
                afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Étudiant modifié avec succès.");
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur de modification",
                    "Impossible de modifier cet étudiant.");
            }
        });
    }

    private void supprimerEtudiant(Etudiant etudiant) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation de suppression");
        confirm.setHeaderText("Supprimer l'étudiant " + etudiant.getNomComplet() + " ?");
        confirm.setContentText("Cette action supprimera également toutes ses notes. Elle est irréversible.");
        confirm.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.OK) {
                if (etudiantDAO.supprimer(etudiant.getId())) {
                    chargerEtudiants();
                }
            }
        });
    }

    private Dialog<Etudiant> creerDialogEtudiant(Etudiant etudiant) {
        Dialog<Etudiant> dialog = new Dialog<>();
        dialog.setTitle(etudiant == null ? "Ajouter un étudiant" : "Modifier l'étudiant");
        dialog.setHeaderText(etudiant == null ? "Le mot de passe par défaut sera 'admin123'." : "Modifiez les informations");

        ButtonType btnValider = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        javafx.scene.layout.GridPane grille = new javafx.scene.layout.GridPane();
        grille.setHgap(10); grille.setVgap(10);
        grille.setPadding(new javafx.geometry.Insets(20));

        TextField matricule = new TextField(etudiant != null ? etudiant.getMatricule() : "");
        TextField login = new TextField(etudiant != null ? etudiant.getNomUtilisateur() : "");
        login.setDisable(etudiant != null); // On ne change pas l'identifiant pour l'instant
        
        TextField nom = new TextField(etudiant != null ? etudiant.getNom() : "");
        TextField prenom = new TextField(etudiant != null ? etudiant.getPrenom() : "");
        TextField email = new TextField(etudiant != null && etudiant.getEmail() != null ? etudiant.getEmail() : "");
        TextField telephone = new TextField(etudiant != null && etudiant.getTelephone() != null ? etudiant.getTelephone() : "");
        ComboBox<String> sexe = new ComboBox<>(FXCollections.observableArrayList("M", "F"));
        sexe.setValue(etudiant != null && etudiant.getSexe() != null ? etudiant.getSexe() : "M");

        grille.addRow(0, new Label("Matricule :"), matricule);
        grille.addRow(1, new Label("Identifiant :"), login);
        grille.addRow(2, new Label("Nom :"),      nom);
        grille.addRow(3, new Label("Prénom :"),   prenom);
        grille.addRow(4, new Label("Email :"),    email);
        grille.addRow(5, new Label("Téléphone :"), telephone);
        grille.addRow(6, new Label("Sexe :"),     sexe);

        dialog.getDialogPane().setContent(grille);

        dialog.setResultConverter(btn -> {
            if (btn == btnValider) {
                Etudiant e = new Etudiant();
                e.setMatricule(matricule.getText().trim());
                e.setNomUtilisateur(login.getText().trim());
                e.setNom(nom.getText().trim());
                e.setPrenom(prenom.getText().trim());
                e.setEmail(email.getText().trim());
                e.setTelephone(telephone.getText().trim());
                e.setSexe(sexe.getValue());
                e.setFiliereId(1);
                e.setAnneeEtude(1);
                return e;
            }
            return null;
        });

        return dialog;
    }

    private void importerDepuisExcel() {
        FileChooser selecteur = new FileChooser();
        selecteur.setTitle("Importer des étudiants depuis Excel");
        selecteur.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier Excel (*.xlsx)", "*.xlsx"));
        File fichier = selecteur.showOpenDialog(tableEtudiants.getScene().getWindow());
        if (fichier != null) {
            try {
                List<Etudiant> importes = new ServiceExcel().importerEtudiants(fichier.getAbsolutePath());
                int succes = 0;
                for (Etudiant e : importes) {
                    if (etudiantDAO.creer(e)) succes++;
                }
                chargerEtudiants();
                afficherAlerte(Alert.AlertType.INFORMATION, "Import terminé",
                    succes + " étudiant(s) importé(s) sur " + importes.size() + ".");
            } catch (RuntimeException e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur d'import", e.getMessage());
            }
        }
    }

    private void exporterVersExcel() {
        FileChooser selecteur = new FileChooser();
        selecteur.setTitle("Exporter les étudiants en Excel");
        selecteur.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier Excel (*.xlsx)", "*.xlsx"));
        selecteur.setInitialFileName("etudiants_export.xlsx");
        File fichier = selecteur.showSaveDialog(tableEtudiants.getScene().getWindow());
        if (fichier != null) {
            try {
                new ServiceExcel().exporterEtudiants(listeEtudiants, fichier.getAbsolutePath());
                afficherAlerte(Alert.AlertType.INFORMATION, "Export réussi",
                    "Liste exportée dans : " + fichier.getName());
            } catch (RuntimeException e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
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

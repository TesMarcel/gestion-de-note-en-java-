package cm.uny.notes.controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
import cm.uny.notes.dao.EnseignantDAO;
import cm.uny.notes.dao.UtilisateurDAO;
import cm.uny.notes.model.Enseignant;
import cm.uny.notes.model.Utilisateur;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * Contrôleur pour la gestion des enseignants (Admin).
 */
public class EnseignantsController implements Initializable {

    @FXML private TextField champRecherche;
    @FXML private TableView<Enseignant> tableEnseignants;
    @FXML private TableColumn<Enseignant, String> colMatricule;
    @FXML private TableColumn<Enseignant, String> colNom;
    @FXML private TableColumn<Enseignant, String> colIdentifiant;
    @FXML private TableColumn<Enseignant, String> colGrade;
    @FXML private TableColumn<Enseignant, String> colSpecialite;
    @FXML private TableColumn<Enseignant, String> colMatieres;
    @FXML private TableColumn<Enseignant, String> colBureau;
    @FXML private TableColumn<Enseignant, Boolean> colStatut;
    @FXML private Button btnAjouter;

    private final EnseignantDAO enseignantDAO = new EnseignantDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final cm.uny.notes.dao.MatiereDAO matiereDAO = new cm.uny.notes.dao.MatiereDAO();
    private ObservableList<Enseignant> listeEnseignants = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerDonnees();

        champRecherche.textProperty().addListener((obs, oldV, newV) -> filtrerEnseignants(newV));
        
        btnAjouter.setOnAction(e -> afficherFormulaireAjout());
    }

    private void configurerColonnes() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomComplet"));
        colIdentifiant.setCellValueFactory(new PropertyValueFactory<>("nomUtilisateur"));
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colGrade.setCellValueFactory(new PropertyValueFactory<>("grade"));
        colSpecialite.setCellValueFactory(new PropertyValueFactory<>("specialite"));
        colMatieres.setCellValueFactory(new PropertyValueFactory<>("matieres"));
        colBureau.setCellValueFactory(new PropertyValueFactory<>("bureau"));
        
        colStatut.setCellValueFactory(new PropertyValueFactory<>("actif"));
        colStatut.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean actif, boolean empty) {
                super.updateItem(actif, empty);
                if (empty || actif == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(actif ? "Actif" : "Inactif");
                    setStyle(actif ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
                }
            }
        });
    }

    private void chargerDonnees() {
        listeEnseignants.setAll(enseignantDAO.obtenirTous());
        tableEnseignants.setItems(listeEnseignants);
    }

    private void filtrerEnseignants(String terme) {
        if (terme == null || terme.isBlank()) {
            chargerDonnees();
            return;
        }
        terme = terme.toLowerCase();
        final String critere = terme;
        ObservableList<Enseignant> filtree = listeEnseignants.filtered(e -> 
            e.getNomComplet().toLowerCase().contains(critere) || 
            e.getMatricule().toLowerCase().contains(critere) ||
            (e.getNomUtilisateur() != null && e.getNomUtilisateur().toLowerCase().contains(critere))
        );
        tableEnseignants.setItems(filtree);
    }

    private void afficherFormulaireAjout() {
        Dialog<Enseignant> dialog = creerDialogEnseignant();
        Optional<Enseignant> resultat = dialog.showAndWait();
        resultat.ifPresent(ens -> {
            // 1. Créer le compte utilisateur d'abord
            Utilisateur u = new Utilisateur();
            u.setNomUtilisateur(ens.getNomUtilisateur());
            
            String hash = BCrypt.withDefaults().hashToString(12, "admin123".toCharArray());
            u.setMotDePasse(hash);
            
            u.setRole(Utilisateur.Role.ENSEIGNANT);
            u.setNomComplet(ens.getNomComplet());
            u.setEmail(ens.getNomUtilisateur() + "@uny.cm");

            int uid = utilisateurDAO.creer(u);
            if (uid > 0) {
                ens.setUtilisateurId(uid);
                // 2. Créer l'enseignant
                if (enseignantDAO.creer(ens)) {
                    // Récupérer l'ID de l'enseignant créé (le DAO devrait le retourner ou on recharge)
                    // Pour simplifier, on récupère le dernier enseignant par utilisateurId
                    Enseignant cree = enseignantDAO.obtenirParUtilisateurId(uid);
                    if (cree != null && ens.getMatieresSelectionnees() != null) {
                        for (cm.uny.notes.model.Matiere m : ens.getMatieresSelectionnees()) {
                            matiereDAO.attribuerEnseignant(m.getId(), cree.getId());
                        }
                    }
                    chargerDonnees();
                    new Alert(Alert.AlertType.INFORMATION, "Enseignant ajouté et matières attribuées avec succès !").show();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Erreur lors de la création du profil enseignant.").show();
                }
            } else {
                new Alert(Alert.AlertType.ERROR, "Erreur lors de la création du compte (identifiant déjà utilisé ?).").show();
            }
        });
    }

    private Dialog<Enseignant> creerDialogEnseignant() {
        Dialog<Enseignant> dialog = new Dialog<>();
        dialog.setTitle("Nouvel Enseignant");
        dialog.setHeaderText("Informations de l'enseignant et attribution des matières.");

        ButtonType btnValider = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        GridPane grille = new GridPane();
        grille.setHgap(10); grille.setVgap(10);
        grille.setPadding(new Insets(20));

        TextField nom = new TextField(); nom.setPromptText("Nom Complet");
        TextField login = new TextField(); login.setPromptText("Identifiant");
        TextField matricule = new TextField(); matricule.setPromptText("Matricule");
        TextField grade = new TextField(); grade.setPromptText("Grade");
        TextField spe = new TextField(); spe.setPromptText("Spécialité");
        TextField bureau = new TextField(); bureau.setPromptText("Bureau");

        ListView<cm.uny.notes.model.Matiere> listeMatieres = new ListView<>();
        listeMatieres.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        listeMatieres.setPrefHeight(150);
        listeMatieres.setItems(FXCollections.observableArrayList(matiereDAO.obtenirToutes()));

        grille.addRow(0, new Label("Nom Complet :"), nom);
        grille.addRow(1, new Label("Identifiant :"), login);
        grille.addRow(2, new Label("Matricule :"), matricule);
        grille.addRow(3, new Label("Grade :"), grade);
        grille.addRow(4, new Label("Spécialité :"), spe);
        grille.addRow(5, new Label("Bureau :"), bureau);
        grille.add(new Label("Attribuer des matières :\n(Ctrl+Clic pour plusieurs)"), 0, 6);
        grille.add(listeMatieres, 1, 6);

        dialog.getDialogPane().setContent(grille);

        dialog.setResultConverter(btn -> {
            if (btn == btnValider) {
                Enseignant e = new Enseignant();
                e.setNomComplet(nom.getText().trim());
                e.setNomUtilisateur(login.getText().trim());
                e.setMatricule(matricule.getText().trim());
                e.setGrade(grade.getText().trim());
                e.setSpecialite(spe.getText().trim());
                e.setBureau(bureau.getText().trim());
                e.setMatieresSelectionnees(new java.util.ArrayList<>(listeMatieres.getSelectionModel().getSelectedItems()));
                return e;
            }
            return null;
        });
        return dialog;
    }
}

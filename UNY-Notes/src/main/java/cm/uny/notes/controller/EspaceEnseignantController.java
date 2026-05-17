package cm.uny.notes.controller;

import cm.uny.notes.dao.MatiereDAO;
import cm.uny.notes.dao.NoteDAO;
import cm.uny.notes.model.Matiere;
import cm.uny.notes.model.Note;
import cm.uny.notes.model.Utilisateur;
import cm.uny.notes.service.ServiceAuthentification;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class EspaceEnseignantController implements Initializable {

    @FXML private ComboBox<Matiere> cbMatieres;
    @FXML private TableView<Note> tableNotes;
    @FXML private TableColumn<Note, String> colMatricule;
    @FXML private TableColumn<Note, String> colNom;
    @FXML private TableColumn<Note, Double> colCC;
    @FXML private TableColumn<Note, Double> colTP;
    @FXML private TableColumn<Note, Double> colExam;
    @FXML private TableColumn<Note, Double> colRattrapage;
    @FXML private TableColumn<Note, Double> colFinale;
    @FXML private TableColumn<Note, String> colMention;

    @FXML private VBox panneauSaisie;
    @FXML private Label lblEtudiantSelect;
    @FXML private Label lblMatriculeSelect;
    @FXML private TextField champCC;
    @FXML private TextField champTP;
    @FXML private TextField champExam;
    @FXML private TextField champRattrapage;
    @FXML private Button btnEnregistrer;
    @FXML private Button btnImprimerPV;
    @FXML private Label lblMessageSaisie;

    private final MatiereDAO matiereDAO = new MatiereDAO();
    private final NoteDAO noteDAO = new NoteDAO();
    private final cm.uny.notes.service.ServicePDF servicePDF = new cm.uny.notes.service.ServicePDF();

    private Note noteCourante;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        desactiverSaisie(true);

        Utilisateur util = ServiceAuthentification.getUtilisateurConnecte();
        if (util != null) {
            chargerMatieres(util.getId());
        }

        cbMatieres.setOnAction(e -> chargerEtudiants());

        tableNotes.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectionnerEtudiant(newSelection);
            }
        });

        btnEnregistrer.setOnAction(e -> sauvegarderNote());
        btnImprimerPV.setOnAction(e -> exporterPDF());
    }

    private void exporterPDF() {
        Matiere matiere = cbMatieres.getValue();
        if (matiere == null || tableNotes.getItems().isEmpty()) return;

        javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
        chooser.setTitle("Enregistrer le PV de notes");
        chooser.setInitialFileName("PV_" + matiere.getCode() + ".pdf");
        chooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        
        java.io.File file = chooser.showSaveDialog(btnImprimerPV.getScene().getWindow());
        if (file != null) {
            servicePDF.genererPV(matiere, tableNotes.getItems(), file.getAbsolutePath());
            lblMessageSaisie.setText("PV généré avec succès !");
        }
    }

    private void configurerColonnes() {
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("etudiantMatricule"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("etudiantNom"));
        colCC.setCellValueFactory(new PropertyValueFactory<>("noteCC"));
        colTP.setCellValueFactory(new PropertyValueFactory<>("noteTP"));
        colExam.setCellValueFactory(new PropertyValueFactory<>("noteExam"));
        colRattrapage.setCellValueFactory(new PropertyValueFactory<>("noteRattrapage"));
        colFinale.setCellValueFactory(new PropertyValueFactory<>("noteFinale"));
        colMention.setCellValueFactory(new PropertyValueFactory<>("mention"));

        remplacerNullParTiret(colCC);
        remplacerNullParTiret(colTP);
        remplacerNullParTiret(colExam);
        remplacerNullParTiret(colRattrapage);
        remplacerNullParTiret(colFinale);
    }

    private void remplacerNullParTiret(TableColumn<Note, Double> colonne) {
        colonne.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("-");
                else setText(String.format("%.2f", item));
            }
        });
    }

    private void chargerMatieres(int utilisateurId) {
        List<Matiere> matieres = matiereDAO.obtenirParEnseignantUtilisateurId(utilisateurId);
        cbMatieres.setItems(FXCollections.observableArrayList(matieres));
        if (matieres.isEmpty()) {
            lblEtudiantSelect.setText("Aucune matière assignée");
            panneauSaisie.setDisable(true);
        } else {
            cbMatieres.setValue(matieres.get(0));
            chargerEtudiants();
        }
    }

    private void chargerEtudiants() {
        Matiere matiere = cbMatieres.getValue();
        if (matiere == null) return;

        List<Note> notes = noteDAO.genererFichesDeNotes(matiere.getFiliereId(), matiere.getSemestreId(), matiere.getId());
        tableNotes.setItems(FXCollections.observableArrayList(notes));
        desactiverSaisie(true);
        lblMessageSaisie.setText("");
    }

    private void selectionnerEtudiant(Note n) {
        noteCourante = n;
        lblEtudiantSelect.setText(n.getEtudiantNom());
        lblMatriculeSelect.setText(n.getEtudiantMatricule());
        
        champCC.setText(n.getNoteCC() != null ? String.valueOf(n.getNoteCC()) : "");
        champTP.setText(n.getNoteTP() != null ? String.valueOf(n.getNoteTP()) : "");
        champExam.setText(n.getNoteExam() != null ? String.valueOf(n.getNoteExam()) : "");
        champRattrapage.setText(n.getNoteRattrapage() != null ? String.valueOf(n.getNoteRattrapage()) : "");
        
        desactiverSaisie(false);
        lblMessageSaisie.setText("");
        champCC.requestFocus();
    }

    private void desactiverSaisie(boolean desactiver) {
        champCC.setDisable(desactiver);
        champTP.setDisable(desactiver);
        champExam.setDisable(desactiver);
        champRattrapage.setDisable(desactiver);
        btnEnregistrer.setDisable(desactiver);
        if (desactiver) {
            lblEtudiantSelect.setText("Sélectionnez un étudiant");
            lblMatriculeSelect.setText("-");
            champCC.clear();
            champTP.clear();
            champExam.clear();
            champRattrapage.clear();
            noteCourante = null;
        }
    }

    private void sauvegarderNote() {
        if (noteCourante == null || cbMatieres.getValue() == null) return;

        Double cc = lireDouble(champCC.getText());
        Double tp = lireDouble(champTP.getText());
        Double exam = lireDouble(champExam.getText());
        Double rat = lireDouble(champRattrapage.getText());

        if ((cc != null && (cc < 0 || cc > 20)) || (tp != null && (tp < 0 || tp > 20)) || 
            (exam != null && (exam < 0 || exam > 20)) || (rat != null && (rat < 0 || rat > 20))) {
            afficherAlerte("Les notes doivent être comprises entre 0 et 20.");
            return;
        }

        noteCourante.setNoteCC(cc);
        noteCourante.setNoteTP(tp);
        noteCourante.setNoteExam(exam);
        noteCourante.setNoteRattrapage(rat);
        
        // s'assurer que les identifiants nécessaires sont là pour un upsert
        if (noteCourante.getMatiereId() == 0) {
            noteCourante.setMatiereId(cbMatieres.getValue().getId());
            noteCourante.setSemestreId(cbMatieres.getValue().getSemestreId());
        }

        if (noteDAO.sauvegarder(noteCourante)) {
            lblMessageSaisie.setText("Note enregistrée !");
            chargerEtudiants(); // Rafraîchit le tableau (et les calculs de base de données comme Note Finale)
            
            // Re-sélectionner l'étudiant
            for (Note n : tableNotes.getItems()) {
                if (n.getEtudiantId() == noteCourante.getEtudiantId()) {
                    tableNotes.getSelectionModel().select(n);
                    break;
                }
            }
        } else {
            afficherAlerte("Erreur lors de l'enregistrement de la note dans la base de données.");
        }
    }

    private Double lireDouble(String texte) {
        if (texte == null || texte.trim().isEmpty()) return null;
        try {
            return Double.parseDouble(texte.replace(",", "."));
        } catch (NumberFormatException e) {
            afficherAlerte("Le format de la note est invalide : " + texte);
            return null;
        }
    }

    private void afficherAlerte(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Erreur de Saisie");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

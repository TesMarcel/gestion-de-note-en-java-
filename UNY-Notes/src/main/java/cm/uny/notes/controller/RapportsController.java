package cm.uny.notes.controller;

import cm.uny.notes.dao.EtudiantDAO;
import cm.uny.notes.dao.NoteDAO;
import cm.uny.notes.model.Etudiant;
import cm.uny.notes.model.Note;
import cm.uny.notes.service.ServiceNotes;
import cm.uny.notes.service.ServicePDF;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Contrôleur de la vue des rapports et bulletins.
 * Génère les bulletins PDF individuels ou par promotion.
 */
public class RapportsController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(RapportsController.class.getName());

    @FXML private ComboBox<Etudiant> cbEtudiant;
    @FXML private ComboBox<String>   cbSemestre;
    @FXML private ComboBox<String>   cbFiliere;
    @FXML private Button btnGenererBulletin;
    @FXML private Button btnGenererPromotion;

    @FXML private Label lblNomEtudiant;
    @FXML private Label lblMatricule;
    @FXML private Label lblFiliere;
    @FXML private Label lblMoyenne;
    @FXML private Label lblMention;
    @FXML private Label lblDecision;

    @FXML private TableView<Note> tableApercu;
    @FXML private TableColumn<Note, String> colMatiere;
    @FXML private TableColumn<Note, String> colCC;
    @FXML private TableColumn<Note, String> colExamen;
    @FXML private TableColumn<Note, String> colFinale;
    @FXML private TableColumn<Note, String> colMention;

    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final NoteDAO noteDAO = new NoteDAO();
    private final ServiceNotes serviceNotes = new ServiceNotes();
    private final ServicePDF servicePDF = new ServicePDF();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbSemestre.getItems().addAll("2024-2025 S1", "2024-2025 S2");
        cbSemestre.setValue("2024-2025 S1");

        chargerEtudiants();

        cbEtudiant.setOnAction(e -> afficherApercu());
        cbSemestre.setOnAction(e -> afficherApercu());

        btnGenererBulletin.setOnAction(e -> genererBulletinIndividuel());
        btnGenererPromotion.setOnAction(e -> genererBulletinsPromotion());

        configurerColonnesApercu();
    }

    private void chargerEtudiants() {
        List<Etudiant> etudiants = etudiantDAO.obtenirTous();
        cbEtudiant.setItems(FXCollections.observableArrayList(etudiants));
        if (!etudiants.isEmpty()) {
            cbEtudiant.setValue(etudiants.get(0));
            afficherApercu();
        }
    }

    private void afficherApercu() {
        Etudiant etudiant = cbEtudiant.getValue();
        if (etudiant == null) return;

        List<Note> notes = noteDAO.obtenirParEtudiantEtSemestre(etudiant.getId(), 1);
        double moyenne = serviceNotes.calculerMoyenne(notes);
        String mention = serviceNotes.calculerMention(moyenne);
        boolean admis = serviceNotes.estAdmis(moyenne);

        lblNomEtudiant.setText(etudiant.getNomComplet());
        lblMatricule.setText("Matricule : " + etudiant.getMatricule());
        lblFiliere.setText("Filière : " + (etudiant.getFiliereLibelle() != null ? etudiant.getFiliereLibelle() : "–"));
        lblMoyenne.setText(String.format("%.2f / 20", moyenne));
        lblMention.setText(mention);
        lblDecision.setText(admis ? "✔ ADMIS(E)" : "✗ NON ADMIS(E)");
        lblDecision.setStyle(admis ? "-fx-text-fill: #00e676;" : "-fx-text-fill: #ef5350;");

        tableApercu.setItems(FXCollections.observableArrayList(notes));
    }

    private void configurerColonnesApercu() {
        colMatiere.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getMatiereIntitule()));
        colCC.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
            d.getValue().getNoteCC() != null ? String.format("%.2f", d.getValue().getNoteCC()) : "–"));
        colExamen.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
            d.getValue().getNoteExam() != null ? String.format("%.2f", d.getValue().getNoteExam()) : "–"));
        colFinale.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
            d.getValue().getNoteFinale() != null ? String.format("%.2f", d.getValue().getNoteFinale()) : "–"));
        colMention.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
            d.getValue().getMention() != null ? d.getValue().getMention() : "–"));
    }

    private void genererBulletinIndividuel() {
        Etudiant etudiant = cbEtudiant.getValue();
        if (etudiant == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection requise", "Veuillez sélectionner un étudiant.");
            return;
        }

        FileChooser selecteur = new FileChooser();
        selecteur.setTitle("Enregistrer le bulletin PDF");
        selecteur.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier PDF (*.pdf)", "*.pdf"));
        selecteur.setInitialFileName("bulletin_" + etudiant.getMatricule() + ".pdf");

        File fichier = selecteur.showSaveDialog(btnGenererBulletin.getScene().getWindow());
        if (fichier != null) {
            try {
                List<Note> notes = noteDAO.obtenirParEtudiantEtSemestre(etudiant.getId(), 1);
                servicePDF.genererBulletin(etudiant, notes, cbSemestre.getValue(), fichier.getAbsolutePath());
                afficherAlerte(Alert.AlertType.INFORMATION, "Bulletin généré",
                    "Le bulletin a été enregistré dans : " + fichier.getName());
            } catch (RuntimeException e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur PDF", e.getMessage());
            }
        }
    }

    private void genererBulletinsPromotion() {
        DirectoryChooser selecteur = new DirectoryChooser();
        selecteur.setTitle("Choisir le dossier de destination");
        File dossier = selecteur.showDialog(btnGenererPromotion.getScene().getWindow());

        if (dossier != null) {
            List<Etudiant> etudiants = etudiantDAO.obtenirTous();
            int succes = 0;
            List<String> echecs = new ArrayList<>();

            for (Etudiant e : etudiants) {
                try {
                    List<Note> notes = noteDAO.obtenirParEtudiantEtSemestre(e.getId(), 1);
                    String chemin = dossier.getAbsolutePath() + File.separator + "bulletin_" + e.getMatricule() + ".pdf";
                    servicePDF.genererBulletin(e, notes, cbSemestre.getValue(), chemin);
                    succes++;
                } catch (RuntimeException ex) {
                    echecs.add(e.getMatricule());
                    LOGGER.log(Level.WARNING, "Impossible de générer le bulletin pour " + e.getMatricule(), ex);
                }
            }

            String msg = succes + " bulletin(s) généré(s).";
            if (!echecs.isEmpty()) msg += "\nÉchecs : " + String.join(", ", echecs);
            afficherAlerte(Alert.AlertType.INFORMATION, "Génération terminée", msg);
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

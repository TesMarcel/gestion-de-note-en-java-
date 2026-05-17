package cm.uny.notes.controller;

import cm.uny.notes.dao.*;
import cm.uny.notes.model.*;
import cm.uny.notes.service.ServiceExcel;
import cm.uny.notes.service.ServicePDF;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Contrôleur de la vue de gestion des notes.
 * Permet la saisie, la modification et l'export des notes.
 */
public class NotesController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(NotesController.class.getName());

    @FXML private ComboBox<Filiere> cbFiliere;
    @FXML private ComboBox<Semestre> cbSemestre;
    @FXML private ComboBox<Matiere> cbMatiere;
    @FXML private TextField champRecherche;

    @FXML private TableView<Note> tableNotes;
    @FXML private TableColumn<Note, String> colMatricule;
    @FXML private TableColumn<Note, String> colEtudiant;
    @FXML private TableColumn<Note, String> colMatiere;
    @FXML private TableColumn<Note, Double> colCC;
    @FXML private TableColumn<Note, Double> colTP;
    @FXML private TableColumn<Note, Double> colExamen;
    @FXML private TableColumn<Note, Double> colRattrapage;
    @FXML private TableColumn<Note, Double> colFinale;
    @FXML private TableColumn<Note, String> colMention;

    @FXML private Label lblTotalNotes;
    @FXML private Label lblMoyenneClasse;
    @FXML private Button btnExporterPDF;
    @FXML private Button btnExporterExcel;
    @FXML private Button btnSauvegarder;

    private final NoteDAO noteDAO = new NoteDAO();
    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final FiliereDAO filiereDAO = new FiliereDAO();
    private final SemestreDAO semestreDAO = new SemestreDAO();
    private final MatiereDAO matiereDAO = new MatiereDAO();
    
    private final ObservableList<Note> listeNotes = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        configurerFiltres();
        
        // On force le chargement initial des notes après que tout soit configuré
        javafx.application.Platform.runLater(this::chargerNotes);

        champRecherche.textProperty().addListener((obs, anc, nouv) -> filtrerNotes(nouv));
        btnSauvegarder.setOnAction(e -> sauvegarderNotes());
        btnExporterExcel.setOnAction(e -> exporterExcel());
        btnExporterPDF.setOnAction(e -> exporterPDF());
    }

    private void configurerColonnes() {
        tableNotes.setEditable(true);

        colMatricule.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEtudiantMatricule()));
        colEtudiant.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEtudiantNom()));
        colMatiere.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMatiereIntitule()));

        StringConverter<Double> convertisseurNote = new StringConverter<>() {
            @Override
            public String toString(Double objet) {
                return objet == null ? "" : String.format(java.util.Locale.US, "%.2f", objet);
            }
            @Override
            public Double fromString(String texte) {
                if (texte == null || texte.isBlank()) return null;
                try {
                    return Double.parseDouble(texte.replace(",", "."));
                } catch (NumberFormatException e) {
                    return -1.0; // Valeur d'erreur pour déclencher l'alerte
                }
            }
        };

        // Colonnes éditables pour CC et Examen (avec SimpleObjectProperty pour accepter le null)
        colCC.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getNoteCC()));
        colCC.setCellFactory(TextFieldTableCell.forTableColumn(convertisseurNote));
        colCC.setOnEditCommit(event -> {
            Note note = event.getRowValue();
            Double val = event.getNewValue();
            
            if (val == null) {
                note.setNoteCC(null);
            } else if (val >= 0 && val <= 20) {
                note.setNoteCC(val);
            } else {
                afficherAlerte(Alert.AlertType.WARNING, "Note Invalide", "La note de Contrôle Continu doit être entre 0 et 20.");
            }
            tableNotes.refresh();
            mettreAJourStatistiques();
        });

        colTP.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getNoteTP()));
        colTP.setCellFactory(TextFieldTableCell.forTableColumn(convertisseurNote));
        colTP.setOnEditCommit(event -> {
            Note note = event.getRowValue();
            Double val = event.getNewValue();
            if (val == null || (val >= 0 && val <= 20)) note.setNoteTP(val);
            else afficherAlerte(Alert.AlertType.WARNING, "Note Invalide", "La note de TP doit être entre 0 et 20.");
            tableNotes.refresh();
            mettreAJourStatistiques();
        });

        colExamen.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getNoteExam()));
        colExamen.setCellFactory(TextFieldTableCell.forTableColumn(convertisseurNote));
        colExamen.setOnEditCommit(event -> {
            Note note = event.getRowValue();
            Double val = event.getNewValue();
            
            if (val == null) {
                note.setNoteExam(null);
            } else if (val >= 0 && val <= 20) {
                note.setNoteExam(val);
            } else {
                afficherAlerte(Alert.AlertType.WARNING, "Note Invalide", "La note d'Examen doit être entre 0 et 20.");
            }
            tableNotes.refresh();
            mettreAJourStatistiques();
        });

        colRattrapage.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getNoteRattrapage()));
        colRattrapage.setCellFactory(TextFieldTableCell.forTableColumn(convertisseurNote));
        colRattrapage.setOnEditCommit(event -> {
            Note note = event.getRowValue();
            Double val = event.getNewValue();
            if (val == null || (val >= 0 && val <= 20)) note.setNoteRattrapage(val);
            else afficherAlerte(Alert.AlertType.WARNING, "Note Invalide", "La note de Rattrapage doit être entre 0 et 20.");
            tableNotes.refresh();
            mettreAJourStatistiques();
        });

        colFinale.setCellValueFactory(data ->
            new SimpleDoubleProperty(data.getValue().getNoteFinale() != null ? data.getValue().getNoteFinale() : 0.0).asObject());
        colMention.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().getMention() != null ? data.getValue().getMention() : "–"));

        // Style couleur pour la mention
        colMention.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String mention, boolean vide) {
                super.updateItem(mention, vide);
                if (vide || mention == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(mention);
                    setStyle(switch (mention) {
                        case "Très Bien" -> "-fx-text-fill: #00e676;";
                        case "Bien" -> "-fx-text-fill: #69f0ae;";
                        case "Assez Bien" -> "-fx-text-fill: #ffca28;";
                        case "Passable" -> "-fx-text-fill: #ffa726;";
                        default -> "-fx-text-fill: #ef5350;";
                    });
                }
            }
        });

        tableNotes.setItems(listeNotes);
    }

    private void configurerFiltres() {
        // Enlève temporairement les actions pour éviter les déclenchements prématurés
        cbFiliere.setOnAction(null);
        cbSemestre.setOnAction(null);
        cbMatiere.setOnAction(null);

        cbFiliere.getItems().addAll(filiereDAO.obtenirToutes());
        cbSemestre.getItems().addAll(semestreDAO.obtenirTous());
        
        if (!cbFiliere.getItems().isEmpty()) {
            cbFiliere.getSelectionModel().selectFirst();
        }
        if (!cbSemestre.getItems().isEmpty()) {
            cbSemestre.getSelectionModel().selectFirst();
        }

        // Charger manuellement les matières initiales selon Filière/Semestre sélectionnés
        chargerMatieresInitiales();

        // Réactiver les écouteurs sur les sélections utilisateur
        cbFiliere.setOnAction(e -> onFiltreChange());
        cbSemestre.setOnAction(e -> onFiltreChange());
        cbMatiere.setOnAction(e -> chargerNotes());
    }

    private void onFiltreChange() {
        chargerMatieresInitiales();
        chargerNotes();
    }

    private void chargerMatieresInitiales() {
        cbMatiere.getItems().clear();
        Filiere f = cbFiliere.getValue();
        Semestre s = cbSemestre.getValue();
        if (f != null && s != null) {
            List<Matiere> matieres = matiereDAO.obtenirParFiliereEtSemestre(f.getId(), s.getId());
            if (matieres != null && !matieres.isEmpty()) {
                cbMatiere.getItems().addAll(matieres);
                cbMatiere.getSelectionModel().selectFirst();
            }
        }
    }

    private void chargerNotes() {
        listeNotes.clear();
        Filiere f = cbFiliere.getValue();
        Semestre s = cbSemestre.getValue();
        Matiere m = cbMatiere.getValue();
        
        if (f != null && s != null && m != null) {
            List<Note> resultats = noteDAO.genererFichesDeNotes(f.getId(), s.getId(), m.getId());
            if (resultats != null) {
                listeNotes.addAll(resultats);
            }
        }
        mettreAJourStatistiques();
        tableNotes.refresh();
    }

    private void filtrerNotes(String terme) {
        if (terme == null || terme.isBlank()) {
            chargerNotes();
            return;
        }
        ObservableList<Note> filtrees = listeNotes.filtered(n ->
            (n.getEtudiantNom() != null && n.getEtudiantNom().toLowerCase().contains(terme.toLowerCase())) ||
            (n.getEtudiantMatricule() != null && n.getEtudiantMatricule().toLowerCase().contains(terme.toLowerCase()))
        );
        tableNotes.setItems(filtrees);
    }

    private void mettreAJourStatistiques() {
        lblTotalNotes.setText("Total : " + listeNotes.size() + " note(s)");
        double moy = listeNotes.stream()
            .filter(n -> n.getNoteFinale() != null)
            .mapToDouble(Note::getNoteFinale)
            .average()
            .orElse(0.0);
        lblMoyenneClasse.setText(String.format("Moy. classe : %.2f/20", moy));
    }

    @FXML
    private void sauvegarderNotes() {
        int succes = 0;
        for (Note note : listeNotes) {
            // L'UPSERT de PostgreSQL gérera les créations ou les mises à jour.
            if (noteDAO.sauvegarder(note)) succes++;
        }
        afficherAlerte(Alert.AlertType.INFORMATION, "Sauvegarde Réussie",
            succes + " fiche(s) étudiante(s) traitée(s) et sauvegardée(s).\nLes notes finales et les mentions ont été calculées !");
            
        // 🔥 Rechargement immédiat de la base pour afficher la moyenne et la mention finales calculées par le Trigger de la DB !
        chargerNotes();
    }

    private void exporterExcel() {
        FileChooser selecteurFichier = new FileChooser();
        selecteurFichier.setTitle("Exporter les notes en Excel");
        selecteurFichier.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Fichier Excel (*.xlsx)", "*.xlsx"));
        selecteurFichier.setInitialFileName("notes_export.xlsx");

        File fichier = selecteurFichier.showSaveDialog(tableNotes.getScene().getWindow());
        if (fichier != null) {
            try {
                new ServiceExcel().exporterNotes(listeNotes, fichier.getAbsolutePath());
                afficherAlerte(Alert.AlertType.INFORMATION, "Export réussi",
                    "Les notes ont été exportées dans : " + fichier.getName());
            } catch (RuntimeException e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur d'export",
                    "Impossible d'exporter : " + e.getMessage());
            }
        }
    }

    private void exporterPDF() {
        Note selection = tableNotes.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection requise", "Veuillez sélectionner un étudiant pour générer son bulletin.");
            return;
        }

        FileChooser selecteur = new FileChooser();
        selecteur.setTitle("Enregistrer le bulletin PDF");
        selecteur.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF (*.pdf)", "*.pdf"));
        selecteur.setInitialFileName("bulletin_" + selection.getEtudiantMatricule() + ".pdf");
        
        File fichier = selecteur.showSaveDialog(tableNotes.getScene().getWindow());
        if (fichier != null) {
            try {
                Etudiant etu = etudiantDAO.obtenirTous().stream()
                        .filter(e -> e.getId() == selection.getEtudiantId())
                        .findFirst().orElse(null);
                        
                if (etu != null) {
                    List<Note> notesEtudiant = noteDAO.obtenirParEtudiantEtSemestre(selection.getEtudiantId(), selection.getSemestreId());
                    new ServicePDF().genererBulletin(etu, notesEtudiant, selection.getSemestreLibelle(), fichier.getAbsolutePath());
                    afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Bulletin PDF généré : " + fichier.getName());
                }
            } catch (Exception e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Génération du PDF impossible : " + e.getMessage());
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

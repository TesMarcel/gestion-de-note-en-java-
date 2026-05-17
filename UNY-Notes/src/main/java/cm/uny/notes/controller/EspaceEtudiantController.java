package cm.uny.notes.controller;

import cm.uny.notes.dao.EtudiantDAO;
import cm.uny.notes.dao.NoteDAO;
import cm.uny.notes.dao.SemestreDAO;
import cm.uny.notes.model.Etudiant;
import cm.uny.notes.model.Note;
import cm.uny.notes.model.Semestre;
import cm.uny.notes.model.Utilisateur;
import cm.uny.notes.service.ServiceAuthentification;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class EspaceEtudiantController implements Initializable {

    @FXML private Label lblInfosEtudiant;
    @FXML private Label lblMoyenneSemestre;
    @FXML private Label lblStatut;
    @FXML private Button btnTelechargerReleve;
    @FXML private ComboBox<Semestre> cbSemestre;

    @FXML private TableView<Note> tableNotes;
    @FXML private TableColumn<Note, String> colMatiere;
    @FXML private TableColumn<Note, Double> colNoteCC;
    @FXML private TableColumn<Note, Double> colNoteExam;
    @FXML private TableColumn<Note, Double> colNoteFinale;
    @FXML private TableColumn<Note, String> colMention;

    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final NoteDAO noteDAO = new NoteDAO();
    private final SemestreDAO semestreDAO = new SemestreDAO();

    private Etudiant etudiantCourant;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();

        // Récupérer l'utilisateur connecté
        Utilisateur util = ServiceAuthentification.getUtilisateurConnecte();
        if (util != null) {
            Optional<Etudiant> optE = etudiantDAO.trouverParUtilisateurId(util.getId());
            if (optE.isPresent()) {
                etudiantCourant = optE.get();
                lblInfosEtudiant.setText(String.format("Matricule : %s  |  Filière : %s  |  Année : %d",
                        etudiantCourant.getMatricule(),
                        etudiantCourant.getFiliereLibelle(),
                        etudiantCourant.getAnneeEtude()));
                
                chargerSemestres();
            } else {
                lblInfosEtudiant.setText("Erreur : Aucun profil étudiant lié à ce compte.");
                btnTelechargerReleve.setDisable(true);
            }
        }

        cbSemestre.setOnAction(e -> chargerNotes());
        btnTelechargerReleve.setOnAction(e -> telechargerReleve());
    }

    private void configurerColonnes() {
        colMatiere.setCellValueFactory(new PropertyValueFactory<>("matiereIntitule"));
        colNoteCC.setCellValueFactory(new PropertyValueFactory<>("noteCC"));
        colNoteExam.setCellValueFactory(new PropertyValueFactory<>("noteExam"));
        colNoteFinale.setCellValueFactory(new PropertyValueFactory<>("noteFinale"));
        colMention.setCellValueFactory(new PropertyValueFactory<>("mention"));

        // Format personnalisé pour les notes nulles (en attente)
        remplacerNullParTiret(colNoteCC);
        remplacerNullParTiret(colNoteExam);
        remplacerNullParTiret(colNoteFinale);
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

    private void chargerSemestres() {
        List<Semestre> semestres = semestreDAO.obtenirTous();
        cbSemestre.setItems(FXCollections.observableArrayList(semestres));
        
        Optional<Semestre> actif = semestres.stream().filter(Semestre::isActif).findFirst();
        actif.ifPresent(s -> cbSemestre.setValue(s));
    }

    private void chargerNotes() {
        if (etudiantCourant == null || cbSemestre.getValue() == null) return;
        
        List<Note> notes = noteDAO.obtenirParEtudiantEtSemestre(etudiantCourant.getId(), cbSemestre.getValue().getId());
        ObservableList<Note> data = FXCollections.observableArrayList(notes);
        tableNotes.setItems(data);
        
        calculerMoyenne(notes);
    }

    private void calculerMoyenne(List<Note> notes) {
        if (notes.isEmpty()) {
            lblMoyenneSemestre.setText("- / 20");
            lblStatut.setText("-");
            return;
        }

        double total = 0;
        int count = 0;
        for (Note n : notes) {
            if (n.getNoteFinale() != null) {
                total += n.getNoteFinale();
                count++;
            }
        }

        if (count == 0) {
            lblMoyenneSemestre.setText("En attente");
            lblStatut.setText("Notes incomplètes");
        } else {
            double moyenne = total / count;
            lblMoyenneSemestre.setText(String.format("%.2f / 20", moyenne));
            lblStatut.setText(moyenne >= 10.0 ? "ADMIS" : "ÉCHEC");
        }
    }

    private void telechargerReleve() {
        // Logique de génération PDF (similaire au module rapport, on pourrait utiliser ServiceRapport)
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Téléchargement");
        alert.setHeaderText("Téléchargement du relevé initié");
        alert.setContentText("Le module complet d'exportation de bulletins traitera cette fonctionnalité prochainement.");
        alert.showAndWait();
    }
}

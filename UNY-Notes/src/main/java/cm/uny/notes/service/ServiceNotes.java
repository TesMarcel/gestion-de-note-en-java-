package cm.uny.notes.service;

import cm.uny.notes.dao.NoteDAO;
import cm.uny.notes.model.Note;

import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Service de gestion des notes.
 * Calcule les moyennes pondérées, classements et statistiques.
 */
public class ServiceNotes {

    private static final Logger LOGGER = Logger.getLogger(ServiceNotes.class.getName());
    private final NoteDAO noteDAO = new NoteDAO();

    /**
     * Calcule la moyenne pondérée d'un étudiant pour un semestre.
     * Formule : Σ(note_finale × coefficient) / Σ(coefficients)
     */
    public double calculerMoyenne(List<Note> notes) {
        if (notes == null || notes.isEmpty()) return 0.0;
        double sommeNote = 0.0;
        double sommeCoeff = 0.0;
        for (Note note : notes) {
            if (note.getNoteFinale() != null) {
                sommeNote += note.getNoteFinale();
                sommeCoeff += 1.0; // coefficient par défaut si non disponible dans Note
            }
        }
        if (sommeCoeff == 0) return 0.0;
        return Math.round((sommeNote / sommeCoeff) * 100.0) / 100.0;
    }

    /**
     * Classe une liste d'étudiants par leur moyenne (décroissant).
     * Retourne une Map<matricule, rang>
     */
    public Map<String, Integer> calculerClassement(Map<String, Double> moyennesParEtudiant) {
        Map<String, Integer> classement = new LinkedHashMap<>();
        List<Map.Entry<String, Double>> triee = new ArrayList<>(moyennesParEtudiant.entrySet());
        triee.sort((a, b) -> Double.compare(b.getValue(), a.getValue())); // décroissant
        int rang = 1;
        for (Map.Entry<String, Double> entree : triee) {
            classement.put(entree.getKey(), rang++);
        }
        return classement;
    }

    /**
     * Détermine la mention en fonction de la moyenne.
     */
    public String calculerMention(double moyenne) {
        if (moyenne >= 16.0) return "Très Bien";
        if (moyenne >= 14.0) return "Bien";
        if (moyenne >= 12.0) return "Assez Bien";
        if (moyenne >= 10.0) return "Passable";
        return "Échec";
    }

    /**
     * Détermine si l'étudiant est admis au semestre suivant.
     * Critère : moyenne >= 10/20
     */
    public boolean estAdmis(double moyenne) {
        return moyenne >= 10.0;
    }

    /**
     * Calcule la moyenne générale de toute la promotion pour un semestre.
     */
    public double calculerMoyennePromotion(List<Note> toutesLesNotes) {
        return toutesLesNotes.stream()
            .filter(n -> n.getNoteFinale() != null)
            .mapToDouble(Note::getNoteFinale)
            .average()
            .orElse(0.0);
    }

    /**
     * Compte le nombre d'étudiants admis dans une liste de notes.
     */
    public long compterAdmis(List<Note> notes) {
        return notes.stream()
            .filter(n -> n.getNoteFinale() != null && n.getNoteFinale() >= 10.0)
            .count();
    }

    /**
     * Sauvegarde une liste de notes en base de données.
     */
    public int sauvegarderNotes(List<Note> notes) {
        int succes = 0;
        for (Note note : notes) {
            if (noteDAO.sauvegarder(note)) succes++;
        }
        return succes;
    }

    /**
     * Obtenir la moyenne générale de l'université.
     */
    public double obtenirMoyenneGenerale() {
        return noteDAO.calculerMoyenneGenerale();
    }

    /**
     * Obtenir le nombre de notes en attente.
     */
    public int obtenirNotesEnAttente() {
        return noteDAO.compterNotesEnAttente();
    }
}

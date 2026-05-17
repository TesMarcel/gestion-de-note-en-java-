package cm.uny.notes.dao;

import cm.uny.notes.model.Note;
import cm.uny.notes.util.GestionnaireDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Accès aux données pour les notes.
 */
public class NoteDAO {

    private static final Logger LOGGER = Logger.getLogger(NoteDAO.class.getName());

    private Connection connexion() {
        return GestionnaireDB.getInstance().getConnexion();
    }

    /** Obtenir les notes d'un étudiant pour un semestre donné */
    public List<Note> obtenirParEtudiantEtSemestre(int etudiantId, int semestreId) {
        List<Note> liste = new ArrayList<>();
        String sql = """
            SELECT n.*,
                   e.nom || ' ' || e.prenom AS etudiant_nom,
                   e.matricule AS etudiant_matricule,
                   m.intitule AS matiere_intitule,
                   s.annee || ' S' || s.numero AS semestre_libelle
            FROM notes n
            JOIN etudiants e ON e.id = n.etudiant_id
            JOIN matieres  m ON m.id = n.matiere_id
            JOIN semestres s ON s.id = n.semestre_id
            WHERE n.etudiant_id = ? AND n.semestre_id = ?
            ORDER BY m.intitule
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            ps.setInt(2, semestreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la récupération des notes", e);
        }
        return liste;
    }

    /** Obtenir toutes les notes d'une matière pour un semestre */
    public List<Note> obtenirParMatiereEtSemestre(int matiereId, int semestreId) {
        List<Note> liste = new ArrayList<>();
        String sql = """
            SELECT n.*,
                   e.nom || ' ' || e.prenom AS etudiant_nom,
                   e.matricule AS etudiant_matricule,
                   m.intitule AS matiere_intitule,
                   s.annee || ' S' || s.numero AS semestre_libelle
            FROM notes n
            JOIN etudiants e ON e.id = n.etudiant_id
            JOIN matieres  m ON m.id = n.matiere_id
            JOIN semestres s ON s.id = n.semestre_id
            WHERE n.matiere_id = ? AND n.semestre_id = ?
            ORDER BY e.nom, e.prenom
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, matiereId);
            ps.setInt(2, semestreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la récupération des notes par matière", e);
        }
        return liste;
    }

    /** Enregistrer ou mettre à jour une note (upsert) */
    public boolean sauvegarder(Note note) {
        // En PostgreSQL, note_finale et mention sont GENERATED ALWAYS... STORED.
        // On ne doit pas essayer de les insérer ou mettre à jour manuellement.
        String sql = """
            INSERT INTO notes(etudiant_id, matiere_id, semestre_id, note_cc, note_tp, note_exam, note_rattrapage)
            VALUES(?,?,?,?,?,?,?)
            ON CONFLICT(etudiant_id, matiere_id, semestre_id)
            DO UPDATE SET note_cc=excluded.note_cc, note_tp=excluded.note_tp, 
                          note_exam=excluded.note_exam, note_rattrapage=excluded.note_rattrapage,
                          modifie_le=CURRENT_TIMESTAMP
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, note.getEtudiantId());
            ps.setInt(2, note.getMatiereId());
            ps.setInt(3, note.getSemestreId());
            setNullableDouble(ps, 4, note.getNoteCC());
            setNullableDouble(ps, 5, note.getNoteTP());
            setNullableDouble(ps, 6, note.getNoteExam());
            setNullableDouble(ps, 7, note.getNoteRattrapage());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la sauvegarde de la note", e);
        }
        return false;
    }

    /** Supprimer une note */
    public boolean supprimer(int id) {
        String sql = "DELETE FROM notes WHERE id = ?";
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la suppression de la note", e);
        }
        return false;
    }

    /** Moyenne générale pour tous les étudiants (tous semestres confondus) */
    public double calculerMoyenneGenerale() {
        String sql = "SELECT AVG(note_finale) FROM notes WHERE note_finale IS NOT NULL";
        try (Statement stmt = connexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return Math.round(rs.getDouble(1) * 100.0) / 100.0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du calcul de la moyenne générale", e);
        }
        return 0.0;
    }

    /** Nombre de notes en attente de saisie (note_finale IS NULL) */
    public int compterNotesEnAttente() {
        String sql = "SELECT COUNT(*) FROM notes WHERE note_finale IS NULL";
        try (Statement stmt = connexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du comptage des notes en attente", e);
        }
        return 0;
    }

    /** Génère la liste d'appel pour la saisie : left join des étudiants et de leurs notes */
    public List<Note> genererFichesDeNotes(int filiereId, int semestreId, int matiereId) {
        List<Note> liste = new ArrayList<>();
        String sql = """
            SELECT e.id AS e_id, e.nom || ' ' || e.prenom AS e_nom, e.matricule AS e_mat,
                   m.id AS m_id, m.intitule AS m_intitule,
                   s.id AS s_id, s.annee || ' S' || s.numero AS s_libelle,
                   n.id AS n_id, n.note_cc, n.note_tp, n.note_exam, n.note_rattrapage, n.note_finale, n.mention, n.saisie_le
            FROM etudiants e
            JOIN matieres m ON m.id = ?
            JOIN semestres s ON s.id = ?
            LEFT JOIN notes n ON n.etudiant_id = e.id AND n.matiere_id = m.id AND n.semestre_id = s.id
            WHERE e.filiere_id = ?
            ORDER BY e.nom, e.prenom
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, matiereId);
            ps.setInt(2, semestreId);
            ps.setInt(3, filiereId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Note n = new Note();
                    n.setId(rs.getInt("n_id")); // sera 0 si null grace au ResultSet
                    n.setEtudiantId(rs.getInt("e_id"));
                    n.setEtudiantNom(rs.getString("e_nom"));
                    n.setEtudiantMatricule(rs.getString("e_mat"));
                    n.setMatiereId(rs.getInt("m_id"));
                    n.setMatiereIntitule(rs.getString("m_intitule"));
                    n.setSemestreId(rs.getInt("s_id"));
                    n.setSemestreLibelle(rs.getString("s_libelle"));
                    
                    double cc = rs.getDouble("note_cc"); n.setNoteCC(rs.wasNull() ? null : cc);
                    double tp = rs.getDouble("note_tp"); n.setNoteTP(rs.wasNull() ? null : tp);
                    double ex = rs.getDouble("note_exam"); n.setNoteExam(rs.wasNull() ? null : ex);
                    double rat = rs.getDouble("note_rattrapage"); n.setNoteRattrapage(rs.wasNull() ? null : rat);
                    double fin = rs.getDouble("note_finale"); n.setNoteFinale(rs.wasNull() ? null : fin);
                    
                    n.setMention(rs.getString("mention"));
                    n.setSaisierLe(rs.getString("saisie_le"));
                    liste.add(n);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur de génération des fiches de notes", e);
        }
        return liste;
    }

    private void setNullableDouble(PreparedStatement ps, int idx, Double val) throws SQLException {
        if (val == null) ps.setNull(idx, Types.REAL);
        else ps.setDouble(idx, val);
    }

    private Note construire(ResultSet rs) throws SQLException {
        Note n = new Note();
        n.setId(rs.getInt("id"));
        n.setEtudiantId(rs.getInt("etudiant_id"));
        n.setEtudiantNom(rs.getString("etudiant_nom"));
        n.setEtudiantMatricule(rs.getString("etudiant_matricule"));
        n.setMatiereId(rs.getInt("matiere_id"));
        n.setMatiereIntitule(rs.getString("matiere_intitule"));
        n.setSemestreId(rs.getInt("semestre_id"));
        n.setSemestreLibelle(rs.getString("semestre_libelle"));
        double cc = rs.getDouble("note_cc"); n.setNoteCC(rs.wasNull() ? null : cc);
        double tp = rs.getDouble("note_tp"); n.setNoteTP(rs.wasNull() ? null : tp);
        double ex = rs.getDouble("note_exam"); n.setNoteExam(rs.wasNull() ? null : ex);
        double rat = rs.getDouble("note_rattrapage"); n.setNoteRattrapage(rs.wasNull() ? null : rat);
        double fin = rs.getDouble("note_finale"); n.setNoteFinale(rs.wasNull() ? null : fin);
        n.setMention(rs.getString("mention"));
        n.setSaisierLe(rs.getString("saisie_le"));
        return n;
    }
}

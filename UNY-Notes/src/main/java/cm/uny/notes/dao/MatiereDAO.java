package cm.uny.notes.dao;

import cm.uny.notes.model.Matiere;
import cm.uny.notes.util.GestionnaireDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MatiereDAO {
    private static final Logger LOGGER = Logger.getLogger(MatiereDAO.class.getName());

    private Connection connexion() {
        return GestionnaireDB.getInstance().getConnexion();
    }

    public List<Matiere> obtenirParFiliereEtSemestre(int filiereId, int semestreId) {
        List<Matiere> liste = new ArrayList<>();
        String sql = """
            SELECT m.*, f.libelle AS filiere_libelle, s.annee AS semestre_libelle 
            FROM matieres m
            JOIN filieres f ON f.id = m.filiere_id
            JOIN semestres s ON s.id = m.semestre_id
            WHERE m.filiere_id = ? AND m.semestre_id = ?
            ORDER BY m.intitule
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, filiereId);
            ps.setInt(2, semestreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(construire(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la récupération des matières", e);
        }
        return liste;
    }

    /** 
     * Récupère toutes les matières d'un enseignant en utilisant l'ID de son compte utilisateur. 
     */
    public List<Matiere> obtenirParEnseignantUtilisateurId(int utilisateurId) {
        List<Matiere> liste = new ArrayList<>();
        String sql = """
            SELECT m.*, f.libelle AS filiere_libelle, s.annee AS semestre_libelle 
            FROM matieres m
            JOIN filieres f ON f.id = m.filiere_id
            JOIN semestres s ON s.id = m.semestre_id
            JOIN enseignants e ON e.id = m.enseignant_id
            WHERE e.utilisateur_id = ?
            ORDER BY m.intitule
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(construire(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur (obtenirParEnseignantUtilisateurId)", e);
        }
        return liste;
    }

    /** Récupère toutes les matières */
    public List<Matiere> obtenirToutes() {
        List<Matiere> liste = new ArrayList<>();
        String sql = """
            SELECT m.*, f.libelle AS filiere_libelle, s.annee AS semestre_libelle 
            FROM matieres m
            JOIN filieres f ON f.id = m.filiere_id
            JOIN semestres s ON s.id = m.semestre_id
            ORDER BY m.code
            """;
        try (Statement stmt = connexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) liste.add(construire(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur (obtenirToutes)", e);
        }
        return liste;
    }

    /** Récupère les matières d'un enseignant spécifique (ID profil) */
    public List<Matiere> obtenirParEnseignant(int enseignantId) {
        List<Matiere> liste = new ArrayList<>();
        String sql = """
            SELECT m.*, f.libelle AS filiere_libelle, s.annee AS semestre_libelle 
            FROM matieres m
            JOIN filieres f ON f.id = m.filiere_id
            JOIN semestres s ON s.id = m.semestre_id
            WHERE m.enseignant_id = ?
            ORDER BY m.intitule
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, enseignantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur (obtenirParEnseignant)", e);
        }
        return liste;
    }

    /** Attribue une matière à un enseignant (ou désattribue si enseignantId est null) */
    public boolean attribuerEnseignant(int matiereId, Integer enseignantId) {
        String sql = "UPDATE matieres SET enseignant_id = ? WHERE id = ?";
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            if (enseignantId == null) ps.setNull(1, java.sql.Types.INTEGER);
            else ps.setInt(1, enseignantId);
            ps.setInt(2, matiereId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'attribution de la matière", e);
        }
        return false;
    }

    private Matiere construire(ResultSet rs) throws SQLException {
        Matiere m = new Matiere();
        m.setId(rs.getInt("id"));
        m.setCode(rs.getString("code"));
        m.setIntitule(rs.getString("intitule"));
        m.setCredits(rs.getInt("credits"));
        m.setCoefficient(rs.getDouble("coefficient"));
        m.setFiliereId(rs.getInt("filiere_id"));
        m.setFiliereLibelle(rs.getString("filiere_libelle"));
        m.setSemestreId(rs.getInt("semestre_id"));
        m.setSemestreLibelle(rs.getString("semestre_libelle"));
        m.setEnseignantId(rs.getInt("enseignant_id"));
        if (rs.wasNull()) m.setEnseignantId(0);
        return m;
    }
}

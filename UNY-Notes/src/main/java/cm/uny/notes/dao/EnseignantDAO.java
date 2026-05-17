package cm.uny.notes.dao;

import cm.uny.notes.model.Enseignant;
import cm.uny.notes.util.GestionnaireDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Accès aux données pour les enseignants.
 */
public class EnseignantDAO {

    private static final Logger LOGGER = Logger.getLogger(EnseignantDAO.class.getName());

    private Connection connexion() {
        return GestionnaireDB.getInstance().getConnexion();
    }

    /** Obtenir tous les enseignants avec leur nom complet, identifiant et matières */
    public List<Enseignant> obtenirTous() {
        List<Enseignant> liste = new ArrayList<>();
        String sql = """
            SELECT e.*, u.nom_complet, u.nom_utilisateur, u.email as user_email,
                   (SELECT string_agg(m.intitule, ', ') FROM matieres m WHERE m.enseignant_id = e.id) as liste_matieres
            FROM enseignants e
            JOIN utilisateurs u ON u.id = e.utilisateur_id
            ORDER BY u.nom_complet
            """;
        try (Statement stmt = connexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) liste.add(construire(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la récupération des enseignants", e);
        }
        return liste;
    }

    /** Créer un nouvel enseignant */
    public boolean creer(Enseignant ens) {
        String sql = "INSERT INTO enseignants(utilisateur_id, matricule, grade, specialite, bureau) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, ens.getUtilisateurId());
            ps.setString(2, ens.getMatricule());
            ps.setString(3, ens.getGrade());
            ps.setString(4, ens.getSpecialite());
            ps.setString(5, ens.getBureau());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la création de l'enseignant", e);
        }
        return false;
    }

    /** Trouver un enseignant par son ID utilisateur (version simplifiée) */
    public Enseignant obtenirParUtilisateurId(int utilisateurId) {
        return trouverParUtilisateurId(utilisateurId).orElse(null);
    }

    /** Trouver un enseignant par son ID utilisateur */
    public Optional<Enseignant> trouverParUtilisateurId(int utilisateurId) {
        String sql = """
            SELECT e.*, u.nom_complet, u.nom_utilisateur, u.email as user_email,
                   (SELECT string_agg(m.intitule, ', ') FROM matieres m WHERE m.enseignant_id = e.id) as liste_matieres
            FROM enseignants e
            JOIN utilisateurs u ON u.id = e.utilisateur_id
            WHERE e.utilisateur_id = ?
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(construire(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la recherche de l'enseignant", e);
        }
        return Optional.empty();
    }

    private Enseignant construire(ResultSet rs) throws SQLException {
        Enseignant e = new Enseignant();
        e.setId(rs.getInt("id"));
        e.setUtilisateurId(rs.getInt("utilisateur_id"));
        e.setMatricule(rs.getString("matricule"));
        e.setGrade(rs.getString("grade"));
        e.setSpecialite(rs.getString("specialite"));
        e.setBureau(rs.getString("bureau"));
        e.setActif(rs.getBoolean("actif"));
        e.setNomComplet(rs.getString("nom_complet"));
        e.setNomUtilisateur(rs.getString("nom_utilisateur"));
        e.setMatieres(rs.getString("liste_matieres"));
        return e;
    }
}

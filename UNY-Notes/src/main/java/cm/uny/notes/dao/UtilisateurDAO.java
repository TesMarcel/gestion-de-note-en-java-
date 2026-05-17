package cm.uny.notes.dao;

import cm.uny.notes.model.Utilisateur;
import cm.uny.notes.util.GestionnaireDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Accès aux données pour les utilisateurs.
 */
public class UtilisateurDAO {

    private static final Logger LOGGER = Logger.getLogger(UtilisateurDAO.class.getName());

    private Connection connexion() {
        return GestionnaireDB.getInstance().getConnexion();
    }

    /** Trouver un utilisateur par son nom d'utilisateur */
    public Optional<Utilisateur> trouverParNomUtilisateur(String nomUtilisateur) {
        String sql = "SELECT * FROM utilisateurs WHERE nom_utilisateur = ? AND actif = TRUE";
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setString(1, nomUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(construire(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la recherche de l'utilisateur", e);
        }
        return Optional.empty();
    }

    /** Obtenir tous les utilisateurs */
    public List<Utilisateur> obtenirTous() {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs ORDER BY nom_complet";
        try (Statement stmt = connexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) liste.add(construire(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la récupération des utilisateurs", e);
        }
        return liste;
    }

    /** Créer un nouvel utilisateur et retourner son ID généré */
    public int creer(Utilisateur u) {
        String sql = "INSERT INTO utilisateurs(nom_utilisateur, mot_de_passe, role, nom_complet, email) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = connexion().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNomUtilisateur());
            ps.setString(2, u.getMotDePasse());
            ps.setString(3, u.getRole().name());
            ps.setString(4, u.getNomComplet());
            ps.setString(5, u.getEmail());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la création de l'utilisateur", e);
        }
        return -1;
    }

    /** Mettre à jour le mot de passe */
    public boolean mettreAJourMotDePasse(int id, String nouveauHash) {
        String sql = "UPDATE utilisateurs SET mot_de_passe = ? WHERE id = ?";
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setString(1, nouveauHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la mise à jour du mot de passe", e);
        }
        return false;
    }

    /** Désactiver un compte utilisateur */
    public boolean desactiver(int id) {
        String sql = "UPDATE utilisateurs SET actif = FALSE WHERE id = ?";
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la désactivation", e);
        }
        return false;
    }

    private Utilisateur construire(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setNomUtilisateur(rs.getString("nom_utilisateur"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setRole(Utilisateur.Role.valueOf(rs.getString("role")));
        u.setNomComplet(rs.getString("nom_complet"));
        u.setEmail(rs.getString("email"));
        u.setActif(rs.getBoolean("actif"));
        u.setCreeLe(rs.getString("cree_le"));
        return u;
    }
}

package cm.uny.notes.dao;

import cm.uny.notes.model.Etudiant;
import cm.uny.notes.util.GestionnaireDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Accès aux données pour les étudiants.
 */
public class EtudiantDAO {

    private static final Logger LOGGER = Logger.getLogger(EtudiantDAO.class.getName());

    private Connection connexion() {
        return GestionnaireDB.getInstance().getConnexion();
    }

    /** Obtenir tous les étudiants avec leur filière et identifiant */
    public List<Etudiant> obtenirTous() {
        List<Etudiant> liste = new ArrayList<>();
        String sql = """
            SELECT e.*, f.libelle || ' – ' || f.niveau AS filiere_libelle, u.nom_utilisateur
            FROM etudiants e
            JOIN filieres f ON f.id = e.filiere_id
            LEFT JOIN utilisateurs u ON u.id = e.utilisateur_id
            ORDER BY e.nom, e.prenom
            """;
        try (Statement stmt = connexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) liste.add(construire(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la récupération des étudiants", e);
        }
        return liste;
    }

    /** Rechercher par nom, prénom ou matricule */
    public List<Etudiant> rechercher(String terme) {
        List<Etudiant> liste = new ArrayList<>();
        String sql = """
            SELECT e.*, f.libelle || ' – ' || f.niveau AS filiere_libelle, u.nom_utilisateur
            FROM etudiants e
            JOIN filieres f ON f.id = e.filiere_id
            LEFT JOIN utilisateurs u ON u.id = e.utilisateur_id
            WHERE LOWER(e.nom) LIKE LOWER(?) OR LOWER(e.prenom) LIKE LOWER(?) OR LOWER(e.matricule) LIKE LOWER(?)
            ORDER BY e.nom, e.prenom
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            String motif = "%" + terme + "%";
            ps.setString(1, motif);
            ps.setString(2, motif);
            ps.setString(3, motif);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la recherche d'étudiants", e);
        }
        return liste;
    }

    /** Obtenir les étudiants d'une filière */
    public List<Etudiant> obtenirParFiliere(int filiereId) {
        List<Etudiant> liste = new ArrayList<>();
        String sql = """
            SELECT e.*, f.libelle || ' – ' || f.niveau AS filiere_libelle, u.nom_utilisateur
            FROM etudiants e
            JOIN filieres f ON f.id = e.filiere_id
            LEFT JOIN utilisateurs u ON u.id = e.utilisateur_id
            WHERE e.filiere_id = ?
            ORDER BY e.nom, e.prenom
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, filiereId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construire(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du filtre par filière", e);
        }
        return liste;
    }

    /** Trouver un étudiant par son matricule */
    public Optional<Etudiant> trouverParMatricule(String matricule) {
        String sql = """
            SELECT e.*, f.libelle || ' – ' || f.niveau AS filiere_libelle, u.nom_utilisateur
            FROM etudiants e
            JOIN filieres f ON f.id = e.filiere_id
            LEFT JOIN utilisateurs u ON u.id = e.utilisateur_id
            WHERE e.matricule = ?
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(construire(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la recherche par matricule", e);
        }
        return Optional.empty();
    }

    /** Trouver un étudiant par son ID Utilisateur (compte de connexion) */
    public Optional<Etudiant> trouverParUtilisateurId(int utilisateurId) {
        String sql = """
            SELECT e.*, f.libelle || ' – ' || f.niveau AS filiere_libelle, u.nom_utilisateur
            FROM etudiants e
            JOIN filieres f ON f.id = e.filiere_id
            LEFT JOIN utilisateurs u ON u.id = e.utilisateur_id
            WHERE e.utilisateur_id = ?
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(construire(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la recherche par utilisateur_id", e);
        }
        return Optional.empty();
    }


    /** Créer un nouvel étudiant */
    public boolean creer(Etudiant e) {
        String sql = """
            INSERT INTO etudiants(matricule, nom, prenom, date_naissance, lieu_naissance,
            sexe, email, telephone, adresse, filiere_id, annee_etude, utilisateur_id)
            VALUES(?,?,?,?::DATE,?,?,?,?,?,?,?,?)
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setString(1, e.getMatricule());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setString(4, e.getDateNaissance() != null && !e.getDateNaissance().isBlank() ? e.getDateNaissance() : null);
            ps.setString(5, e.getLieuNaissance());
            ps.setString(6, e.getSexe());
            ps.setString(7, e.getEmail());
            ps.setString(8, e.getTelephone());
            ps.setString(9, e.getAdresse());
            ps.setInt(10, e.getFiliereId());
            ps.setInt(11, e.getAnneeEtude());
            if (e.getUtilisateurId() == null) ps.setNull(12, Types.INTEGER);
            else ps.setInt(12, e.getUtilisateurId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la création de l'étudiant", ex);
        }
        return false;
    }

    /** Mettre à jour un étudiant existant */
    public boolean mettreAJour(Etudiant et) {
        String sql = """
            UPDATE etudiants SET nom=?, prenom=?, date_naissance=?::DATE, lieu_naissance=?,
            sexe=?, email=?, telephone=?, adresse=?, filiere_id=?, annee_etude=?, utilisateur_id=?
            WHERE id=?
            """;
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setString(1, et.getNom());
            ps.setString(2, et.getPrenom());
            ps.setString(3, et.getDateNaissance() != null && !et.getDateNaissance().isBlank() ? et.getDateNaissance() : null);
            ps.setString(4, et.getLieuNaissance());
            ps.setString(5, et.getSexe());
            ps.setString(6, et.getEmail());
            ps.setString(7, et.getTelephone());
            ps.setString(8, et.getAdresse());
            ps.setInt(9, et.getFiliereId());
            ps.setInt(10, et.getAnneeEtude());
            if (et.getUtilisateurId() == null) ps.setNull(11, Types.INTEGER);
            else ps.setInt(11, et.getUtilisateurId());
            ps.setInt(12, et.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la mise à jour de l'étudiant", e);
        }
        return false;
    }

    /** Supprimer un étudiant */
    public boolean supprimer(int id) {
        String sql = "DELETE FROM etudiants WHERE id = ?";
        try (PreparedStatement ps = connexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la suppression de l'étudiant", e);
        }
        return false;
    }

    /** Nombre total d'étudiants */
    public int compter() {
        String sql = "SELECT COUNT(*) FROM etudiants";
        try (Statement stmt = connexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du comptage", e);
        }
        return 0;
    }

    private Etudiant construire(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();
        e.setId(rs.getInt("id"));
        e.setMatricule(rs.getString("matricule"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setDateNaissance(rs.getString("date_naissance"));
        e.setLieuNaissance(rs.getString("lieu_naissance"));
        e.setSexe(rs.getString("sexe"));
        e.setEmail(rs.getString("email"));
        e.setTelephone(rs.getString("telephone"));
        e.setAdresse(rs.getString("adresse"));
        e.setFiliereId(rs.getInt("filiere_id"));
        e.setFiliereLibelle(rs.getString("filiere_libelle"));
        e.setAnneeEtude(rs.getInt("annee_etude"));
        int uid = rs.getInt("utilisateur_id");
        e.setUtilisateurId(rs.wasNull() ? null : uid);
        e.setNomUtilisateur(rs.getString("nom_utilisateur")); // Récupéré via jointure
        e.setInscritLe(rs.getString("inscrit_le"));
        return e;
    }
}

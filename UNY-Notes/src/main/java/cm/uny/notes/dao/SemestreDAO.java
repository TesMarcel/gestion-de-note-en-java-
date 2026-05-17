package cm.uny.notes.dao;

import cm.uny.notes.model.Semestre;
import cm.uny.notes.util.GestionnaireDB;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SemestreDAO {
    private static final Logger LOGGER = Logger.getLogger(SemestreDAO.class.getName());

    private Connection connexion() {
        return GestionnaireDB.getInstance().getConnexion();
    }

    public List<Semestre> obtenirTous() {
        List<Semestre> liste = new ArrayList<>();
        String sql = "SELECT * FROM semestres ORDER BY annee DESC, numero ASC";
        try (Statement stmt = connexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Semestre s = new Semestre();
                s.setId(rs.getInt("id"));
                s.setAnnee(rs.getString("annee"));
                s.setNumero(rs.getInt("numero"));
                s.setActif(rs.getBoolean("actif"));
                liste.add(s);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la récupération des semestres", e);
        }
        return liste;
    }
}

package cm.uny.notes.dao;

import cm.uny.notes.model.Filiere;
import cm.uny.notes.util.GestionnaireDB;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FiliereDAO {
    private static final Logger LOGGER = Logger.getLogger(FiliereDAO.class.getName());

    private Connection connexion() {
        return GestionnaireDB.getInstance().getConnexion();
    }

    public List<Filiere> obtenirToutes() {
        List<Filiere> liste = new ArrayList<>();
        String sql = "SELECT * FROM filieres ORDER BY code";
        try (Statement stmt = connexion().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Filiere f = new Filiere();
                f.setId(rs.getInt("id"));
                f.setCode(rs.getString("code"));
                f.setLibelle(rs.getString("libelle"));
                f.setNiveau(Filiere.Niveau.valueOf(rs.getString("niveau")));
                liste.add(f);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la récupération des filières", e);
        }
        return liste;
    }
}

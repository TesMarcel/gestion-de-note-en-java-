package cm.uny.notes.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Gestionnaire de connexion à la base de données PostgreSQL.
 * Implémente le patron Singleton pour garantir une seule connexion active.
 *
 * Configuration : définir les variables d'environnement (ou modifier les
 * constantes) :
 * DB_URL → jdbc:postgresql://localhost:5432/uny_notes
 * DB_USER → postgres
 * DB_PASSWORD → votre_mot_de_passe
 */
public class GestionnaireDB {

    private static final Logger LOGGER = Logger.getLogger(GestionnaireDB.class.getName());

    // ── Paramètres de connexion ─────────────────────────────────────────────
    // Modifiez ces 3 valeurs avec vos informations PostgreSQL :
    private static final String URL_DB = "jdbc:postgresql://localhost:5432/uny_notes";
    // ↑ hôte ↑ port ↑ nom de la base
    private static final String USER_DB = "postgres"; // utilisateur PostgreSQL
    private static final String PASS_DB = "ninhovvs1"; // ← remplacez ici !

    private static GestionnaireDB instance;
    private Connection connexion;

    private GestionnaireDB() {
        try {
            Class.forName("org.postgresql.Driver");
            connexion = DriverManager.getConnection(URL_DB, USER_DB, PASS_DB);
            connexion.setAutoCommit(true);
            initialiserSchema();
            LOGGER.info("Connexion PostgreSQL établie : " + URL_DB);
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Driver PostgreSQL introuvable dans le classpath", e);
            throw new RuntimeException("Driver PostgreSQL manquant.", e);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Impossible de se connecter à PostgreSQL. Vérifiez que PostgreSQL est démarré et que la base 'uny_notes' existe.",
                    e);
            throw new RuntimeException(
                    "Connexion PostgreSQL échouée. Vérifiez l'URL, l'utilisateur et le mot de passe.", e);
        }
    }

    public static synchronized GestionnaireDB getInstance() {
        if (instance == null) {
            instance = new GestionnaireDB();
        }
        return instance;
    }

    public Connection getConnexion() {
        try {
            if (connexion == null || connexion.isClosed()) {
                LOGGER.warning("Connexion perdue, tentative de reconnexion…");
                connexion = DriverManager.getConnection(URL_DB, USER_DB, PASS_DB);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Impossible de rétablir la connexion PostgreSQL", e);
        }
        return connexion;
    }

    /**
     * Initialise le schéma de la base de données depuis schema.sql.
     */
    private void initialiserSchema() {
        try (InputStream is = getClass().getResourceAsStream("/cm/uny/notes/db/schema.sql")) {
            if (is == null) {
                LOGGER.severe("Fichier schema.sql introuvable dans les ressources.");
                return;
            }
            String sql;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8))) {
                sql = reader.lines().collect(Collectors.joining("\n"));
            }

            // Exécution du script en une seule commande (bien supporté par le driver natif PgSQL)
            try (Statement stmt = connexion.createStatement()) {
                stmt.execute(sql);
                LOGGER.info("Schéma PostgreSQL vérifié/initialisé avec succès.");
            }

            initialiserMotDePasseAdmin();

        } catch (IOException | SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur critique lors de l'initialisation du schéma SQL. " 
                    + "Vérifiez que schema.sql est valide.", e);
        }
    }

    private boolean tableExiste(String nomTable) {
        String sql = "SELECT EXISTS (SELECT FROM information_schema.tables WHERE table_name = ?)";
        try (var ps = connexion.prepareStatement(sql)) {
            ps.setString(1, nomTable.toLowerCase());
            try (var rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Garantit que le compte admin existe avec le bon mot de passe.
     * Identifiants : admin / admin123
     */
    private void initialiserMotDePasseAdmin() throws SQLException {
        String verif = "SELECT mot_de_passe FROM utilisateurs WHERE nom_utilisateur = 'admin'";
        try (var stmt = connexion.createStatement();
                var rs = stmt.executeQuery(verif)) {

            String hashBcrypt = at.favre.lib.crypto.bcrypt.BCrypt.withDefaults()
                    .hashToString(12, "admin123".toCharArray());

            if (!rs.next()) {
                // L'admin n'existe pas du tout, on le crée
                LOGGER.info("Création du compte admin par défaut...");
                String sql = "INSERT INTO utilisateurs (nom_utilisateur, mot_de_passe, role, nom_complet, email, actif) "
                        +
                        "VALUES ('admin', ?, 'ADMIN', 'Administrateur Système', 'admin@uy1.cm', TRUE)";
                try (var ps = connexion.prepareStatement(sql)) {
                    ps.setString(1, hashBcrypt);
                    ps.executeUpdate();
                }
                LOGGER.info("Compte admin créé → admin / admin123");
            } else {
                // Forcer la mise à jour quoiqu'il arrive pour garantir l'accès
                LOGGER.info("Réinitialisation forcée du mot de passe admin (sécurité)...");
                try (var ps = connexion.prepareStatement(
                        "UPDATE utilisateurs SET mot_de_passe = ? WHERE nom_utilisateur = 'admin'")) {
                    ps.setString(1, hashBcrypt);
                    ps.executeUpdate();
                }
                LOGGER.info("Mot de passe admin initialisé.");
            }
        }
    }

    /** Ferme proprement la connexion à la sortie de l'application. */
    public void fermer() {
        if (connexion != null) {
            try {
                connexion.close();
                LOGGER.info("Connexion PostgreSQL fermée.");
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Erreur à la fermeture de la connexion", e);
            }
        }
    }
}

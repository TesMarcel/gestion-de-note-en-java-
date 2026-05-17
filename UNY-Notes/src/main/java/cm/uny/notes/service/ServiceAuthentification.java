package cm.uny.notes.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import cm.uny.notes.dao.UtilisateurDAO;
import cm.uny.notes.model.Utilisateur;

import java.util.Optional;
import java.util.logging.Logger;

/**
 * Service d'authentification gérant la connexion par rôle.
 * Utilise BCrypt pour la vérification sécurisée des mots de passe.
 */
public class ServiceAuthentification {

    private static final Logger LOGGER = Logger.getLogger(ServiceAuthentification.class.getName());
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    // Session courante
    private static Utilisateur utilisateurConnecte;

    /**
     * Authentifie un utilisateur par son nom et mot de passe.
     *
     * @param nomUtilisateur le nom d'utilisateur
     * @param motDePasse     le mot de passe en clair
     * @return Optional contenant l'utilisateur si l'authentification réussit
     */
    public Optional<Utilisateur> connecter(String nomUtilisateur, String motDePasse) {
        if (nomUtilisateur == null || nomUtilisateur.isBlank() ||
            motDePasse == null || motDePasse.isBlank()) {
            return Optional.empty();
        }

        Optional<Utilisateur> optUtil = utilisateurDAO.trouverParNomUtilisateur(nomUtilisateur.trim());
        if (optUtil.isEmpty()) {
            LOGGER.warning("Tentative de connexion échouée pour : " + nomUtilisateur);
            return Optional.empty();
        }

        Utilisateur util = optUtil.get();
        BCrypt.Result resultat = BCrypt.verifyer().verify(
            motDePasse.toCharArray(),
            util.getMotDePasse()
        );

        if (resultat.verified) {
            utilisateurConnecte = util;
            LOGGER.info("Connexion réussie : " + util.getNomComplet() + " (" + util.getRoleLibelle() + ")");
            return Optional.of(util);
        }

        LOGGER.warning("Mot de passe incorrect pour : " + nomUtilisateur);
        return Optional.empty();
    }

    /** Déconnecter l'utilisateur courant */
    public static void deconnecter() {
        utilisateurConnecte = null;
    }

    /** Obtenir l'utilisateur actuellement connecté */
    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    /** Vérifier si un utilisateur est connecté */
    public static boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    /** Vérifier si l'utilisateur connecté est administrateur */
    public static boolean estAdmin() {
        return estConnecte() && utilisateurConnecte.getRole() == Utilisateur.Role.ADMIN;
    }

    /** Vérifier si l'utilisateur connecté est enseignant */
    public static boolean estEnseignant() {
        return estConnecte() && utilisateurConnecte.getRole() == Utilisateur.Role.ENSEIGNANT;
    }
}

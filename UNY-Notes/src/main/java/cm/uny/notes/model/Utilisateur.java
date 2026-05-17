package cm.uny.notes.model;

/**
 * Modèle représentant un utilisateur du système.
 * Rôles possibles : ADMIN, ENSEIGNANT, ETUDIANT
 */
public class Utilisateur {

    public enum Role { ADMIN, ENSEIGNANT, ETUDIANT }

    private int id;
    private String nomUtilisateur;
    private String motDePasse;
    private Role role;
    private String nomComplet;
    private String email;
    private boolean actif;
    private String creeLe;

    public Utilisateur() {}

    public Utilisateur(int id, String nomUtilisateur, String motDePasse,
                       Role role, String nomComplet, String email, boolean actif) {
        this.id = id;
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.role = role;
        this.nomComplet = nomComplet;
        this.email = email;
        this.actif = actif;
    }

    // ── Getters / Setters ────────────────────────────────────────
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public String getCreeLe() { return creeLe; }
    public void setCreeLe(String creeLe) { this.creeLe = creeLe; }

    public String getRoleLibelle() {
        return switch (role) {
            case ADMIN      -> "Administrateur";
            case ENSEIGNANT -> "Enseignant";
            case ETUDIANT   -> "Étudiant";
        };
    }

    @Override
    public String toString() {
        return nomComplet + " (" + getRoleLibelle() + ")";
    }
}

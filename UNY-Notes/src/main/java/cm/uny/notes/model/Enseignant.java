package cm.uny.notes.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Modèle représentant un enseignant.
 */
public class Enseignant {

    private int id;
    private int utilisateurId;
    private String matricule;
    private String grade;
    private String specialite;
    private String bureau;
    private boolean actif;
    private String nomComplet; // Pour affichage (jointure utilisateur)
    private String nomUtilisateur; // Pour les tests (identifiant)
    private String matieres; // Liste des matières assignées (libellé pour le tableau)
    private List<Matiere> matieresSelectionnees = new ArrayList<>(); // Pour le formulaire

    public Enseignant() {}

    public List<Matiere> getMatieresSelectionnees() { return matieresSelectionnees; }
    public void setMatieresSelectionnees(List<Matiere> matieresSelectionnees) { this.matieresSelectionnees = matieresSelectionnees; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(int utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    public String getBureau() { return bureau; }
    public void setBureau(String bureau) { this.bureau = bureau; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }

    public String getMatieres() { return matieres; }
    public void setMatieres(String matieres) { this.matieres = matieres; }

    @Override
    public String toString() {
        return nomComplet != null ? nomComplet : matricule;
    }
}

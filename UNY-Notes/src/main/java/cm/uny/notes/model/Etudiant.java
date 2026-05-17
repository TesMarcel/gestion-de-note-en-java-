package cm.uny.notes.model;

/**
 * Modèle représentant un étudiant inscrit à l'université.
 */
public class Etudiant {

    private int id;
    private String matricule;
    private String nom;
    private String prenom;
    private String dateNaissance;
    private String lieuNaissance;
    private String sexe;
    private String email;
    private String telephone;
    private String adresse;
    private int filiereId;
    private String filiereLibelle;  // jointure pour affichage
    private int anneeEtude;
    private Integer utilisateurId;
    private String nomUtilisateur; // jointure pour les tests
    private String inscritLe;

    public Etudiant() {}

    public Etudiant(String matricule, String nom, String prenom,
                    int filiereId, int anneeEtude) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.filiereId = filiereId;
        this.anneeEtude = anneeEtude;
    }

    // ── Getters / Setters ────────────────────────────────────────
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getNomComplet() { return nom + " " + prenom; }

    public String getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(String dateNaissance) { this.dateNaissance = dateNaissance; }

    public String getLieuNaissance() { return lieuNaissance; }
    public void setLieuNaissance(String lieuNaissance) { this.lieuNaissance = lieuNaissance; }

    public String getSexe() { return sexe; }
    public void setSexe(String sexe) { this.sexe = sexe; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public int getFiliereId() { return filiereId; }
    public void setFiliereId(int filiereId) { this.filiereId = filiereId; }

    public String getFiliereLibelle() { return filiereLibelle; }
    public void setFiliereLibelle(String filiereLibelle) { this.filiereLibelle = filiereLibelle; }

    public int getAnneeEtude() { return anneeEtude; }
    public void setAnneeEtude(int anneeEtude) { this.anneeEtude = anneeEtude; }

    public Integer getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Integer utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }

    public String getInscritLe() { return inscritLe; }
    public void setInscritLe(String inscritLe) { this.inscritLe = inscritLe; }

    @Override
    public String toString() {
        return "[" + matricule + "] " + getNomComplet();
    }
}

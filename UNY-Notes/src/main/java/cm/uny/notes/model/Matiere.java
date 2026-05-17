package cm.uny.notes.model;

/**
 * Modèle représentant une matière (Unité d'Enseignement).
 */
public class Matiere {

    private int id;
    private String code;
    private String intitule;
    private int credits;
    private double coefficient;
    private int filiereId;
    private String filiereLibelle;
    private int semestreId;
    private String semestreLibelle;
    private Integer enseignantId;
    private String enseignantNom;

    public Matiere() {}

    public Matiere(String code, String intitule, int credits,
                   double coefficient, int filiereId, int semestreId) {
        this.code = code;
        this.intitule = intitule;
        this.credits = credits;
        this.coefficient = coefficient;
        this.filiereId = filiereId;
        this.semestreId = semestreId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getIntitule() { return intitule; }
    public void setIntitule(String intitule) { this.intitule = intitule; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public double getCoefficient() { return coefficient; }
    public void setCoefficient(double coefficient) { this.coefficient = coefficient; }

    public int getFiliereId() { return filiereId; }
    public void setFiliereId(int filiereId) { this.filiereId = filiereId; }

    public String getFiliereLibelle() { return filiereLibelle; }
    public void setFiliereLibelle(String filiereLibelle) { this.filiereLibelle = filiereLibelle; }

    public int getSemestreId() { return semestreId; }
    public void setSemestreId(int semestreId) { this.semestreId = semestreId; }

    public String getSemestreLibelle() { return semestreLibelle; }
    public void setSemestreLibelle(String semestreLibelle) { this.semestreLibelle = semestreLibelle; }

    public Integer getEnseignantId() { return enseignantId; }
    public void setEnseignantId(Integer enseignantId) { this.enseignantId = enseignantId; }

    public String getEnseignantNom() { return enseignantNom; }
    public void setEnseignantNom(String enseignantNom) { this.enseignantNom = enseignantNom; }

    @Override
    public String toString() { return "[" + code + "] " + intitule; }
}

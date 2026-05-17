package cm.uny.notes.model;

/**
 * Modèle représentant un semestre académique.
 * Exemples : 2024-2025 / Semestre 1
 */
public class Semestre {

    private int id;
    private String annee;
    private int numero;
    private boolean actif;

    public Semestre() {}

    public Semestre(int id, String annee, int numero, boolean actif) {
        this.id = id;
        this.annee = annee;
        this.numero = numero;
        this.actif = actif;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAnnee() { return annee; }
    public void setAnnee(String annee) { this.annee = annee; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public String getLibelle() {
        return annee + " – Semestre " + numero;
    }

    @Override
    public String toString() { return getLibelle(); }
}
